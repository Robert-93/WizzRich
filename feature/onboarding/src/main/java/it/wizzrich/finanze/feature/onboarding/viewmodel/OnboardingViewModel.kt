package it.wizzrich.finanze.feature.onboarding.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import it.wizzrich.finanze.core.common.money.Money
import it.wizzrich.finanze.domain.model.Conto
import it.wizzrich.finanze.domain.model.DatiOnboarding
import it.wizzrich.finanze.domain.model.Debito
import it.wizzrich.finanze.domain.model.ObiettivoRisparmio
import it.wizzrich.finanze.domain.model.TipoConto
import it.wizzrich.finanze.domain.model.TipoDebito
import it.wizzrich.finanze.domain.model.TipoObiettivo
import it.wizzrich.finanze.domain.usecase.CompletaOnboarding
import it.wizzrich.finanze.domain.usecase.SaltaOnboarding
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val step: Int = 0,
    val paydayTesto: String = FinancialCycle.PAYDAY_DEFAULT.toString(),
    val stipendioTesto: String = "",
    val nomeConto: String = "",
    val tipoConto: TipoConto = TipoConto.CONTO_CORRENTE,
    val conti: List<Conto> = emptyList(),
    val nomeDebito: String = "",
    val tipoDebito: TipoDebito = TipoDebito.MUTUO,
    val residuoTesto: String = "",
    val rataTesto: String = "",
    val giornoAddebitoTesto: String = "1",
    val debiti: List<Debito> = emptyList(),
    val nomeObiettivo: String = "Fondo emergenza",
    val obiettivoTesto: String = "",
    val errore: String? = null,
    val salvando: Boolean = false,
    val terminato: Boolean = false,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val completaOnboarding: CompletaOnboarding,
    private val saltaOnboarding: SaltaOnboarding,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    fun aggiornaPayday(v: String) = _state.update {
        it.copy(paydayTesto = FinancialCycle.filtraInputGiorno(v), errore = null)
    }

    fun aggiornaStipendio(v: String) = _state.update { it.copy(stipendioTesto = v, errore = null) }
    fun aggiornaNomeConto(v: String) = _state.update { it.copy(nomeConto = v) }
    fun aggiornaTipoConto(v: TipoConto) = _state.update { it.copy(tipoConto = v) }
    fun aggiornaNomeDebito(v: String) = _state.update { it.copy(nomeDebito = v) }
    fun aggiornaTipoDebito(v: TipoDebito) = _state.update { it.copy(tipoDebito = v) }
    fun aggiornaResiduo(v: String) = _state.update { it.copy(residuoTesto = v) }
    fun aggiornaRata(v: String) = _state.update { it.copy(rataTesto = v) }

    fun aggiornaGiornoAddebito(v: String) = _state.update {
        it.copy(giornoAddebitoTesto = FinancialCycle.filtraInputGiorno(v), errore = null)
    }

    fun aggiornaNomeObiettivo(v: String) = _state.update { it.copy(nomeObiettivo = v) }
    fun aggiornaObiettivoImporto(v: String) = _state.update { it.copy(obiettivoTesto = v) }

    fun aggiungiConto() {
        val s = _state.value
        if (s.nomeConto.isBlank()) {
            _state.update { it.copy(errore = "Inserisci il nome del conto") }
            return
        }
        val nuovo = Conto(nome = s.nomeConto.trim(), tipo = s.tipoConto)
        _state.update {
            it.copy(
                conti = it.conti + nuovo,
                nomeConto = "",
                errore = null,
            )
        }
    }

    fun aggiungiDebito() {
        val s = _state.value
        if (s.nomeDebito.isBlank()) {
            _state.update { it.copy(errore = "Inserisci il nome del debito") }
            return
        }
        val residuo = Money.parseItaliano(s.residuoTesto)?.cents
        val rata = Money.parseItaliano(s.rataTesto)?.cents
        if (residuo == null || rata == null) {
            _state.update { it.copy(errore = "Residuo e rata devono essere importi validi") }
            return
        }
        val giornoAddebito = FinancialCycle.parseGiornoDelMese(s.giornoAddebitoTesto)
        if (giornoAddebito == null) {
            _state.update {
                it.copy(errore = "Giorno addebito non valido: inserisci un giorno tra 1 e 28")
            }
            return
        }
        val nuovo = Debito(
            nome = s.nomeDebito.trim(),
            tipo = s.tipoDebito,
            residuoCents = residuo,
            importoInizialeCents = residuo,
            rataCents = rata,
            giornoAddebito = giornoAddebito,
        )
        _state.update {
            it.copy(
                debiti = it.debiti + nuovo,
                nomeDebito = "",
                residuoTesto = "",
                rataTesto = "",
                giornoAddebitoTesto = "1",
                errore = null,
            )
        }
    }

    fun avanti() {
        val s = _state.value
        when (s.step) {
            0 -> {
                val payday = FinancialCycle.parseGiornoDelMese(s.paydayTesto)
                if (payday == null) {
                    _state.update { it.copy(errore = "Giorno accredito tra 1 e 28") }
                    return
                }
                _state.update {
                    it.copy(
                        step = 1,
                        paydayTesto = payday.toString(),
                        errore = null,
                    )
                }
            }
            1 -> {
                if (s.conti.isEmpty()) {
                    _state.update { it.copy(errore = "Aggiungi almeno un conto o una carta") }
                    return
                }
                _state.update { it.copy(step = 2, errore = null) }
            }
            2 -> _state.update { it.copy(step = 3, errore = null) }
            3 -> completa()
        }
    }

    fun indietro() {
        _state.update { it.copy(step = (it.step - 1).coerceAtLeast(0), errore = null) }
    }

    fun completa() {
        viewModelScope.launch {
            _state.update { it.copy(salvando = true, errore = null) }
            try {
                val s = _state.value
                val payday = FinancialCycle.parseGiornoDelMese(s.paydayTesto)
                    ?: FinancialCycle.PAYDAY_DEFAULT
                val stipendio = Money.parseItaliano(s.stipendioTesto)?.cents
                val obiettivoCents = Money.parseItaliano(s.obiettivoTesto)?.cents
                val obiettivo = if (s.nomeObiettivo.isNotBlank() && obiettivoCents != null && obiettivoCents > 0) {
                    ObiettivoRisparmio(
                        nome = s.nomeObiettivo.trim(),
                        tipo = TipoObiettivo.FONDO_EMERGENZA,
                        obiettivoCents = obiettivoCents,
                        priorita = 1,
                    )
                } else if (s.nomeObiettivo.isNotBlank()) {
                    ObiettivoRisparmio(
                        nome = s.nomeObiettivo.trim(),
                        tipo = TipoObiettivo.FONDO_EMERGENZA,
                        obiettivoCents = obiettivoCents ?: 0L,
                        priorita = 1,
                    )
                } else null

                completaOnboarding(
                    DatiOnboarding(
                        paydayDay = payday,
                        stipendioMedioCents = stipendio,
                        conti = s.conti,
                        debiti = s.debiti,
                        obiettivo = obiettivo,
                        completato = true,
                    ),
                )
                _state.update { it.copy(salvando = false, terminato = true) }
            } catch (t: Throwable) {
                _state.update { it.copy(salvando = false, errore = t.message ?: "Salvataggio non riuscito") }
            }
        }
    }

    fun salta() {
        viewModelScope.launch {
            _state.update { it.copy(salvando = true) }
            try {
                val payday = FinancialCycle.parseGiornoDelMese(_state.value.paydayTesto)
                    ?: FinancialCycle.PAYDAY_DEFAULT
                saltaOnboarding(payday)
                _state.update { it.copy(salvando = false, terminato = true) }
            } catch (t: Throwable) {
                _state.update { it.copy(salvando = false, errore = t.message ?: "Operazione non riuscita") }
            }
        }
    }
}
