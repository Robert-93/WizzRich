package it.wizzrich.finanze.feature.budget.viewmodel

import it.wizzrich.finanze.core.common.money.Money
import it.wizzrich.finanze.domain.budget.LivelloAlertBudget
import it.wizzrich.finanze.domain.model.RiepilogoBudget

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

/** Stato UI locale (dialog / snack / busy), separato dal flusso domain. */
internal data class BudgetChromeState(
    val dialogCategoriaId: Long? = null,
    val dialogLimiteTesto: String = "",
    val messaggioSnack: String? = null,
    val busy: Boolean = false,
)

internal fun RiepilogoBudget.toBudgetUiState(chrome: BudgetChromeState): BudgetUiState {
    val previsione = previsioneFineCicloCents
    val previsioneLabel = if (previsione >= 0) {
        "Con questo ritmo chiuderai a +${Money(previsione).formatEuro()}"
    } else {
        "Con questo ritmo chiuderai a -${Money(-previsione).formatEuro()}"
    }
    val dialogNome = voci
        .firstOrNull { it.categoryId == chrome.dialogCategoriaId }
        ?.categoriaNome
        .orEmpty()
    return BudgetUiState(
        cicloLabel = cicloLabel,
        disponibileOggiLabel = Money(disponibileOggiCents).formatEuro(),
        disponibileCicloLabel = Money(disponibileCicloCents).formatEuro(),
        previsioneLabel = previsioneLabel,
        previsionePositiva = previsione >= 0,
        speseFisseLabel = Money(speseFisseInArrivoCents).formatEuro(),
        quotaRisparmioLabel = Money(quotaRisparmioCents).formatEuro(),
        giorniRimanenti = giorniRimanenti,
        alert = alert.map { BudgetAlertUi(it.messaggio, it.livello) },
        voci = voci.map { v ->
            val limite = v.limiteCents
            val progresso = when {
                limite == null || limite == 0L -> 0f
                else -> v.percentuale.toFloat().coerceIn(0f, 1.5f).coerceAtMost(1f)
            }
            BudgetVoceUi(
                categoryId = v.categoryId,
                nome = v.categoriaNome,
                spesoLabel = Money(v.spesoCents).formatEuro(),
                limiteLabel = limite?.let { Money(it).formatEuro() },
                percentualeLabel = limite?.let { "${(v.percentuale * 100).toInt()}%" },
                progresso = progresso,
                livello = v.livello,
                limiteCents = limite,
            )
        },
        dialogCategoriaId = chrome.dialogCategoriaId,
        dialogCategoriaNome = dialogNome,
        dialogLimiteTesto = chrome.dialogLimiteTesto,
        messaggioSnack = chrome.messaggioSnack,
        busy = chrome.busy,
    )
}
