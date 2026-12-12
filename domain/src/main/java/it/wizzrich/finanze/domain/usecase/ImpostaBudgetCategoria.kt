package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.domain.model.Budget
import it.wizzrich.finanze.domain.repository.BudgetRepository
import it.wizzrich.finanze.domain.repository.SettingsRepository
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

/** Imposta o aggiorna il limite di budget per una categoria nel ciclo corrente. */
class ImpostaBudgetCategoria @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val calcolaCiclo: CalcolaCicloFinanziario,
    private val budgetRepository: BudgetRepository,
) {
    suspend operator fun invoke(
        categoryId: Long,
        limiteCents: Long,
        riferimento: LocalDate = LocalDate.now(),
    ): Long {
        require(limiteCents >= 0L) { "Il limite budget non può essere negativo" }
        val settings = settingsRepository.getImpostazioni()
        val ciclo = calcolaCiclo(settings.paydayDay, riferimento)
        val now = Instant.now()
        return budgetRepository.upsert(
            Budget(
                categoryId = categoryId,
                cicloInizio = ciclo.inizio,
                cicloFine = ciclo.fine,
                limiteCents = limiteCents,
                creatoIl = now,
                aggiornatoIl = now,
            ),
        )
    }
}
