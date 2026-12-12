package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.domain.budget.BudgetCalcoli
import it.wizzrich.finanze.domain.budget.RataDebitoInCiclo
import it.wizzrich.finanze.domain.model.RiepilogoDashboard
import it.wizzrich.finanze.domain.model.StatoDebito
import it.wizzrich.finanze.domain.model.TipoMovimento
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
 * Osserva il riepilogo dashboard sul ciclo finanziario corrente.
 * Disponibile ciclo = entrate - spese.
 * Disponibile oggi = (disponibile - rate fisse in arrivo - quota risparmio) / giorni rimanenti.
 */
class CalcolaRiepilogoDashboard @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val calcolaCiclo: CalcolaCicloFinanziario,
    private val transactionRepository: TransactionRepository,
    private val incomeRepository: IncomeRepository,
    private val debtRepository: DebtRepository,
    private val savingGoalRepository: SavingGoalRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(riferimento: LocalDate = LocalDate.now()): Flow<RiepilogoDashboard> {
        return settingsRepository.osservaImpostazioni().flatMapLatest { settings ->
            val ciclo = calcolaCiclo(settings.paydayDay, riferimento)
            combine(
                incomeRepository.osservaSommaNelPeriodo(ciclo.inizio, ciclo.fine),
                transactionRepository.osservaSommaPerTipoNelPeriodo(
                    TipoMovimento.USCITA,
                    ciclo.inizio,
                    ciclo.fine,
                ),
                debtRepository.osservaDebiti(),
                savingGoalRepository.osservaObiettivi(),
            ) { entrate, speso, debiti, obiettivi ->
                val disponibile = entrate - speso
                val rate = debiti
                    .filter { it.stato == StatoDebito.ATTIVO }
                    .map { RataDebitoInCiclo(it.giornoAddebito, it.rataCents) }
                val speseFisse = BudgetCalcoli.speseFisseDebitiInArrivoCents(
                    rateAttive = rate,
                    oggi = riferimento,
                    cicloInizio = ciclo.inizio,
                    cicloFine = ciclo.fine,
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
                val giorniRimanenti = BudgetCalcoli.giorniInclusivi(riferimento, ciclo.fine)
                val giorniTrascorsi = BudgetCalcoli.giorniInclusivi(ciclo.inizio, riferimento)
                val giorniCiclo = BudgetCalcoli.giorniInclusivi(ciclo.inizio, ciclo.fine)
                RiepilogoDashboard(
                    cicloInizio = ciclo.inizio,
                    cicloFine = ciclo.fine,
                    cicloLabel = ciclo.formatRangeItaliano(),
                    paydayDay = settings.paydayDay,
                    entrateCents = entrate,
                    spesoCents = speso,
                    disponibileCents = disponibile,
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
                    prossimoPayday = ciclo.prossimoPayday(),
                    giorniAlProssimoPayday = ciclo.giorniAlProssimoPayday(riferimento),
                    onboardingCompletato = settings.onboardingCompletato,
                    nomeUtente = settings.nomeUtente,
                )
            }
        }
    }
}
