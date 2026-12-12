package it.wizzrich.finanze.feature.budget.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import it.wizzrich.finanze.core.common.money.Money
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * ViewModel Budget (Fase 3).
 *
 * Nota KSP/Hilt: la classe annotata resta magra (pochi flussi + update),
 * mentre mapping UI e data class vivono in [BudgetUiModels]. Evita il
 * `combine` a 5 flussi nello stesso file di `@HiltViewModel`, che su
 * KSP2/Windows ha prodotto `PROCESSING_ERROR` opachi senza `e: [ksp]`.
 */
@HiltViewModel
class BudgetViewModel @Inject constructor(
    osservaRiepilogo: OsservaRiepilogoBudget,
    private val impostaBudget: ImpostaBudgetCategoria,
    private val applica503020: ApplicaBudget503020,
) : ViewModel() {

    private val chrome = MutableStateFlow(BudgetChromeState())

    private val _eventi = MutableSharedFlow<String>()
    val eventi: SharedFlow<String> = _eventi.asSharedFlow()

    val state: StateFlow<BudgetUiState> = combine(
        osservaRiepilogo(),
        chrome,
    ) { riepilogo, chromeState ->
        riepilogo.toBudgetUiState(chromeState)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        BudgetUiState(
            cicloLabel = FinancialCycle.of(LocalDate.now(), 20).formatRangeItaliano(),
        ),
    )

    fun apriDialogLimite(categoryId: Long, limiteAttualeCents: Long?) {
        val testo = if (limiteAttualeCents != null && limiteAttualeCents > 0) {
            Money(limiteAttualeCents).formatEuro()
                .replace("€", "")
                .replace("\u00A0", "")
                .trim()
                .replace(".", "")
        } else {
            ""
        }
        chrome.update {
            it.copy(dialogCategoriaId = categoryId, dialogLimiteTesto = testo)
        }
    }

    fun aggiornaLimiteTesto(testo: String) {
        chrome.update { it.copy(dialogLimiteTesto = testo) }
    }

    fun chiudiDialog() {
        chrome.update {
            it.copy(dialogCategoriaId = null, dialogLimiteTesto = "")
        }
    }

    fun salvaLimite() {
        val catId = chrome.value.dialogCategoriaId ?: return
        val money = Money.parseItaliano(chrome.value.dialogLimiteTesto)
        if (money == null) {
            viewModelScope.launch { _eventi.emit("Importo non valido") }
            return
        }
        viewModelScope.launch {
            chrome.update { it.copy(busy = true) }
            runCatching { impostaBudget(catId, money.cents) }
                .onSuccess {
                    chiudiDialog()
                    _eventi.emit("Budget aggiornato")
                }
                .onFailure { err ->
                    _eventi.emit(err.message ?: "Errore nel salvataggio")
                }
            chrome.update { it.copy(busy = false) }
        }
    }

    fun applicaSuggerimento503020() {
        viewModelScope.launch {
            chrome.update { it.copy(busy = true) }
            val risultato = applica503020()
            val errore = risultato.messaggioErrore
            if (errore != null) {
                _eventi.emit(errore)
            } else {
                _eventi.emit(
                    "Applicato 50/30/20 su ${risultato.applicati} categorie " +
                        "(base ${Money(risultato.baseCents).formatEuro()})",
                )
            }
            chrome.update { it.copy(busy = false) }
        }
    }

    fun consumaMessaggio() {
        chrome.update { it.copy(messaggioSnack = null) }
    }
}
