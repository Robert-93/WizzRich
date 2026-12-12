package it.wizzrich.finanze.feature.transactions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.wizzrich.finanze.core.common.money.Money
import it.wizzrich.finanze.domain.model.TipoEntrata
import it.wizzrich.finanze.domain.usecase.AggiungiEntrata
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class AggiungiEntrataUiState(
    val importoTesto: String = "",
    val tipo: TipoEntrata = TipoEntrata.STIPENDIO,
    val nota: String = "",
    val errore: String? = null,
    val salvato: Boolean = false,
    val inSalvataggio: Boolean = false,
)

@HiltViewModel
class AggiungiEntrataViewModel @Inject constructor(
    private val aggiungiEntrata: AggiungiEntrata,
) : ViewModel() {

    private val _state = MutableStateFlow(AggiungiEntrataUiState())
    val state: StateFlow<AggiungiEntrataUiState> = _state.asStateFlow()

    fun aggiornaImporto(testo: String) {
        _state.update { it.copy(importoTesto = testo, errore = null) }
    }

    fun selezionaTipo(tipo: TipoEntrata) {
        _state.update { it.copy(tipo = tipo) }
    }

    fun aggiornaNota(testo: String) {
        _state.update { it.copy(nota = testo) }
    }

    fun salva() {
        val corrente = _state.value
        if (corrente.inSalvataggio) return
        val money = Money.parseItaliano(corrente.importoTesto)
        if (money == null || money.cents <= 0) {
            _state.update { it.copy(errore = "Inserisci un importo valido") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(inSalvataggio = true, errore = null) }
            runCatching {
                aggiungiEntrata(
                    importoCents = money.cents,
                    tipo = corrente.tipo,
                    dataAccredito = LocalDate.now(),
                    nota = corrente.nota,
                    // Seed: Stipendio=12, Extra=13
                    categoryId = when (corrente.tipo) {
                        TipoEntrata.STIPENDIO -> 12L
                        TipoEntrata.EXTRA -> 13L
                        TipoEntrata.ALTRO -> 13L
                    },
                )
            }.onSuccess {
                _state.update { it.copy(inSalvataggio = false, salvato = true) }
            }.onFailure { e ->
                _state.update {
                    it.copy(
                        inSalvataggio = false,
                        errore = e.message ?: "Salvataggio non riuscito",
                    )
                }
            }
        }
    }
}
