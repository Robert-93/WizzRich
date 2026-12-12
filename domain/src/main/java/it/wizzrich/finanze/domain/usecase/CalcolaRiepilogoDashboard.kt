package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.domain.model.RiepilogoDashboard
import it.wizzrich.finanze.domain.model.TipoMovimento
import it.wizzrich.finanze.domain.repository.IncomeRepository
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
 * Disponibile = entrate ciclo − spese ciclo (totali semplici, senza budget).
 */
class CalcolaRiepilogoDashboard @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val calcolaCiclo: CalcolaCicloFinanziario,
    private val transactionRepository: TransactionRepository,
    private val incomeRepository: IncomeRepository,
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
            ) { entrate, speso ->
                RiepilogoDashboard(
                    cicloInizio = ciclo.inizio,
                    cicloFine = ciclo.fine,
                    cicloLabel = ciclo.formatRangeItaliano(),
                    paydayDay = settings.paydayDay,
                    entrateCents = entrate,
                    spesoCents = speso,
                    disponibileCents = entrate - speso,
                    prossimoPayday = ciclo.prossimoPayday(),
                    giorniAlProssimoPayday = ciclo.giorniAlProssimoPayday(riferimento),
                    onboardingCompletato = settings.onboardingCompletato,
                    nomeUtente = settings.nomeUtente,
                )
            }
        }
    }
}
