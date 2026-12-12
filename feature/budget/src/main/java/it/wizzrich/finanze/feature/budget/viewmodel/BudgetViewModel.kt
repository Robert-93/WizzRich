package it.wizzrich.finanze.feature.budget.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import it.wizzrich.finanze.core.common.money.Money
import it.wizzrich.finanze.domain.budget.LivelloAlertBudget
import it.wizzrich.finanze.domain.usecase.ApplicaBudget503020
import it.wizzrich.finanze.domain.usecase.ImpostaBudgetCategoria
import it.wizzrich.finanze.domain.usecase.OsservaRiepilogoBudget
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class BudgetVoceUi(
    val categoryId: Long,
    val nome: String,
    val spesoLabel: String,
    val limiteLabel: String?,
    val percentualeLabel: String?,
    val progresso: Float,
    val livello: LivelloAlertBudget,
    val limiteCents: Long?,
)

data class BudgetAlertUi(
    val messaggio: String,
    val livello: LivelloAlertBudget,
)

data class BudgetUiState(
    val cicloLabel: String = "",
    val disponibileOggiLabel: String = Money.ZERO.formatEuro(),
    val disponibileCicloLabel: String = Money.ZERO.formatEuro(),
    val previsioneLabel: String = "",
    val previsionePositiva: Boolean = true,
    val speseFisseLabel: String = Money.ZERO.formatEuro(),
    val quotaRisparmioLabel: String = Money.ZERO.formatEuro(),
    val giorniRimanenti: Int = 0,
    val alert: List<BudgetAlertUi> = emptyList(),
    val voci: List<BudgetVoceUi> = emptyList(),
    val dialogCategoriaId: Long? = null,
    val dialogCategoriaNome: String = "",
    val dialogLimiteTesto: String = "",
    val messaggioSnack: String? = null,
    val busy: Boolean = false,
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    osservaRiepilogo: OsservaRiepilogoBudget,
    private val impostaBudget: ImpostaBudgetCategoria,
    private val applica503020: ApplicaBudget503020,
) : ViewModel() {

    private val dialogCategoriaId = MutableStateFlow<Long?>(null)
    private val dialogLimiteTesto = MutableStateFlow("")
    private val messaggioSnack = MutableStateFlow<String?>(null)
    private val busy = MutableStateFlow(false)

    private val _eventi = MutableSharedFlow<String>()
    val eventi: SharedFlow<String> = _eventi.asSharedFlow()

    val state: StateFlow<BudgetUiState> = combine(
        osservaRiepilogo(),
        dialogCategoriaId,
        dialogLimiteTesto,
        messaggioSnack,
        busy,
    ) { r, dialogId, limiteTesto, snack, isBusy ->
        val previsione = r.previsioneFineCicloCents
        val previsioneLabel = if (previsione >= 0) {
            "Con questo ritmo chiuderai a +${Money(previsione).formatEuro()}"
        } else {
            "Con questo ritmo chiuderai a −${Money(-previsione).formatEuro()}"
        }
        val dialogNome = r.voci.firstOrNull { it.categoryId == dialogId }?.categoriaNome.orEmpty()
        BudgetUiState(
            cicloLabel = r.cicloLabel,
            disponibileOggiLabel = Money(r.disponibileOggiCents).formatEuro(),
            disponibileCicloLabel = Money(r.disponibileCicloCents).formatEuro(),
            previsioneLabel = previsioneLabel,
            previsionePositiva = previsione >= 0,
            speseFisseLabel = Money(r.speseFisseInArrivoCents).formatEuro(),
            quotaRisparmioLabel = Money(r.quotaRisparmioCents).formatEuro(),
            giorniRimanenti = r.giorniRimanenti,
            alert = r.alert.map { BudgetAlertUi(it.messaggio, it.livello) },
            voci = r.voci.map { v ->
                val progresso = when {
                    v.limiteCents == null || v.limiteCents == 0L -> 0f
                    else -> (v.percentuale.toFloat()).coerceIn(0f, 1.5f).coerceAtMost(1f)
                }
                BudgetVoceUi(
                    categoryId = v.categoryId,
                    nome = v.categoriaNome,
                    spesoLabel = Money(v.spesoCents).formatEuro(),
                    limiteLabel = v.limiteCents?.let { Money(it).formatEuro() },
                    percentualeLabel = v.limiteCents?.let { "${(v.percentuale * 100).toInt()}%" },
                    progresso = progresso,
                    livello = v.livello,
                    limiteCents = v.limiteCents,
                )
            },
            dialogCategoriaId = dialogId,
            dialogCategoriaNome = dialogNome,
            dialogLimiteTesto = limiteTesto,
            messaggioSnack = snack,
            busy = isBusy,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        BudgetUiState(
            cicloLabel = FinancialCycle.of(LocalDate.now(), 20).formatRangeItaliano(),
        ),
    )

    fun apriDialogLimite(categoryId: Long, limiteAttualeCents: Long?) {
        dialogCategoriaId.value = categoryId
        dialogLimiteTesto.value = if (limiteAttualeCents != null && limiteAttualeCents > 0) {
            Money(limiteAttualeCents).formatEuro()
                .replace("€", "")
                .replace("\u00A0", "")
                .trim()
                .replace(".", "")
        } else {
            ""
        }
    }

    fun aggiornaLimiteTesto(testo: String) {
        dialogLimiteTesto.value = testo
    }

    fun chiudiDialog() {
        dialogCategoriaId.value = null
        dialogLimiteTesto.value = ""
    }

    fun salvaLimite() {
        val catId = dialogCategoriaId.value ?: return
        val money = Money.parseItaliano(dialogLimiteTesto.value)
        if (money == null) {
            viewModelScope.launch { _eventi.emit("Importo non valido") }
            return
        }
        viewModelScope.launch {
            busy.value = true
            runCatching { impostaBudget(catId, money.cents) }
                .onSuccess {
                    chiudiDialog()
                    _eventi.emit("Budget aggiornato")
                }
                .onFailure {
                    _eventi.emit(it.message ?: "Errore nel salvataggio")
                }
            busy.value = false
        }
    }

    fun applicaSuggerimento503020() {
        viewModelScope.launch {
            busy.value = true
            val risultato = applica503020()
            if (risultato.messaggioErrore != null) {
                _eventi.emit(risultato.messaggioErrore!!)
            } else {
                _eventi.emit(
                    "Applicato 50/30/20 su ${risultato.applicati} categorie " +
                        "(base ${Money(risultato.baseCents).formatEuro()})",
                )
            }
            busy.value = false
        }
    }

    fun consumaMessaggio() {
        messaggioSnack.value = null
    }
}
