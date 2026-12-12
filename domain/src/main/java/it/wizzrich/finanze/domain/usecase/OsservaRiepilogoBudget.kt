package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.domain.budget.BudgetCalcoli
import it.wizzrich.finanze.domain.budget.LivelloAlertBudget
import it.wizzrich.finanze.domain.budget.RataDebitoInCiclo
import it.wizzrich.finanze.domain.model.AlertBudget
import it.wizzrich.finanze.domain.model.Budget
import it.wizzrich.finanze.domain.model.Categoria
import it.wizzrich.finanze.domain.model.Debito
import it.wizzrich.finanze.domain.model.Movimento
import it.wizzrich.finanze.domain.model.ObiettivoRisparmio
import it.wizzrich.finanze.domain.model.RiepilogoBudget
import it.wizzrich.finanze.domain.model.StatoDebito
import it.wizzrich.finanze.domain.model.VoceBudgetCategoria
import it.wizzrich.finanze.domain.repository.BudgetRepository
import it.wizzrich.finanze.domain.repository.CategoryRepository
import it.wizzrich.finanze.domain.repository.DebtRepository
import it.wizzrich.finanze.domain.repository.IncomeRepository
import it.wizzrich.finanze.domain.repository.SavingGoalRepository
import it.wizzrich.finanze.domain.repository.SettingsRepository
import it.wizzrich.finanze.domain.repository.TransactionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import java.time.LocalDate
import javax.inject.Inject

/**
 * Osserva budget, speso per categoria, «disponibile oggi» e previsione fine ciclo.
 */
class OsservaRiepilogoBudget @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val calcolaCiclo: CalcolaCicloFinanziario,
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository,
    private val incomeRepository: IncomeRepository,
    private val categoryRepository: CategoryRepository,
    private val debtRepository: DebtRepository,
    private val savingGoalRepository: SavingGoalRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(riferimento: LocalDate = LocalDate.now()): Flow<RiepilogoBudget> {
        return settingsRepository.osservaImpostazioni().flatMapLatest { settings ->
            val ciclo = calcolaCiclo(settings.paydayDay, riferimento)
            val core = combine(
                budgetRepository.osservaNelCiclo(ciclo.inizio),
                transactionRepository.osservaUsciteNelPeriodo(ciclo.inizio, ciclo.fine),
                incomeRepository.osservaSommaNelPeriodo(ciclo.inizio, ciclo.fine),
                categoryRepository.osservaCategorie(),
                debtRepository.osservaDebiti(),
            ) { budgets, uscite, entrate, categorie, debiti ->
                CoreSnapshot(budgets, uscite, entrate, categorie, debiti)
            }
            combine(core, savingGoalRepository.osservaObiettivi()) { snap, obiettivi ->
                costruisci(
                    riferimento = riferimento,
                    cicloInizio = ciclo.inizio,
                    cicloFine = ciclo.fine,
                    cicloLabel = ciclo.formatRangeItaliano(),
                    paydayDay = settings.paydayDay,
                    stipendioMedioCents = settings.stipendioMedioCents,
                    budgets = snap.budgets,
                    uscite = snap.uscite,
                    entrate = snap.entrate,
                    categorie = snap.categorie,
                    debiti = snap.debiti,
                    obiettivi = obiettivi,
                )
            }
        }
    }

    private data class CoreSnapshot(
        val budgets: List<Budget>,
        val uscite: List<Movimento>,
        val entrate: Long,
        val categorie: List<Categoria>,
        val debiti: List<Debito>,
    )

    private fun costruisci(
        riferimento: LocalDate,
        cicloInizio: LocalDate,
        cicloFine: LocalDate,
        cicloLabel: String,
        paydayDay: Int,
        stipendioMedioCents: Long?,
        budgets: List<Budget>,
        uscite: List<Movimento>,
        entrate: Long,
        categorie: List<Categoria>,
        debiti: List<Debito>,
        obiettivi: List<ObiettivoRisparmio>,
    ): RiepilogoBudget {
        val speso = uscite.sumOf { it.importoCents }
        val disponibile = entrate - speso
        val nomi = categorie.associate { it.id to it.nome }

        val spesoPerCategoria = uscite
            .groupBy { it.categoryId }
            .mapNotNull { (catId, list) ->
                catId?.let { it to list.sumOf { m -> m.importoCents } }
            }
            .toMap()

        val budgetPerCategoria = budgets
            .mapNotNull { b -> b.categoryId?.let { it to b } }
            .toMap()

        val parentsUscita = categorie.filter { it.perUscite && it.parentId == null }.map { it.id }
        val categoryIds = (
            parentsUscita +
                spesoPerCategoria.keys +
                budgetPerCategoria.keys
            ).toSortedSet()

        val voci = categoryIds.map { catId ->
            val limite = budgetPerCategoria[catId]?.limiteCents
            val spesoCat = spesoPerCategoria[catId] ?: 0L
            val perc = if (limite != null) {
                BudgetCalcoli.percentualeUsata(spesoCat, limite)
            } else {
                0.0
            }
            val livello = if (limite != null) {
                BudgetCalcoli.livelloAlert(perc)
            } else {
                LivelloAlertBudget.OK
            }
            VoceBudgetCategoria(
                categoryId = catId,
                categoriaNome = nomi[catId] ?: "Senza categoria",
                limiteCents = limite,
                spesoCents = spesoCat,
                percentuale = perc,
                livello = livello,
            )
        }.sortedWith(
            compareByDescending<VoceBudgetCategoria> {
                when {
                    it.limiteCents != null -> it.livello.ordinal + 10
                    it.spesoCents > 0 -> 1
                    else -> 0
                }
            }.thenByDescending { it.percentuale }
                .thenBy { it.categoriaNome },
        )

        val alert = voci
            .filter { it.limiteCents != null && it.livello != LivelloAlertBudget.OK }
            .map { v ->
                val pctLabel = (v.percentuale * 100).toInt()
                val messaggio = when (v.livello) {
                    LivelloAlertBudget.SUPERATO ->
                        "${v.categoriaNome}: budget superato ($pctLabel%)"
                    LivelloAlertBudget.ATTENZIONE ->
                        "${v.categoriaNome}: hai raggiunto l'80% del budget ($pctLabel%)"
                    LivelloAlertBudget.OK -> ""
                }
                AlertBudget(
                    categoryId = v.categoryId,
                    categoriaNome = v.categoriaNome,
                    percentuale = v.percentuale,
                    livello = v.livello,
                    messaggio = messaggio,
                )
            }

        val rate = debiti
            .filter { it.stato == StatoDebito.ATTIVO }
            .map { RataDebitoInCiclo(it.giornoAddebito, it.rataCents) }
        val speseFisse = BudgetCalcoli.speseFisseDebitiInArrivoCents(
            rateAttive = rate,
            oggi = riferimento,
            cicloInizio = cicloInizio,
            cicloFine = cicloFine,
        )
        val quotaRisparmio = obiettivi.sumOf { o ->
            BudgetCalcoli.quotaRisparmioObiettivoCents(
                obiettivoCents = o.obiettivoCents,
                accumulatoCents = o.accumulatoCents,
                dataObiettivo = o.dataObiettivo,
                riferimento = riferimento,
                completato = o.completato,
            )
        }
        val giorniRimanenti = BudgetCalcoli.giorniInclusivi(riferimento, cicloFine)
        val giorniTrascorsi = BudgetCalcoli.giorniInclusivi(cicloInizio, riferimento)
        val giorniCiclo = BudgetCalcoli.giorniInclusivi(cicloInizio, cicloFine)

        return RiepilogoBudget(
            cicloInizio = cicloInizio,
            cicloFine = cicloFine,
            cicloLabel = cicloLabel,
            paydayDay = paydayDay,
            entrateCents = entrate,
            spesoCents = speso,
            disponibileCicloCents = disponibile,
            speseFisseInArrivoCents = speseFisse,
            quotaRisparmioCents = quotaRisparmio,
            giorniRimanenti = giorniRimanenti,
            disponibileOggiCents = BudgetCalcoli.disponibileOggiCents(
                disponibileCents = disponibile,
                speseFisseInArrivoCents = speseFisse,
                quotaRisparmioCents = quotaRisparmio,
                giorniRimanenti = giorniRimanenti,
            ),
            previsioneFineCicloCents = BudgetCalcoli.previsioneFineCicloCents(
                entrateCents = entrate,
                spesoCents = speso,
                giorniTrascorsi = giorniTrascorsi,
                giorniCiclo = giorniCiclo,
            ),
            voci = voci,
            alert = alert,
            stipendioMedioCents = stipendioMedioCents,
        )
    }
}
