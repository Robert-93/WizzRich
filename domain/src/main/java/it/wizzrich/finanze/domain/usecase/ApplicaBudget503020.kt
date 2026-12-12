package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.domain.budget.BudgetCalcoli
import it.wizzrich.finanze.domain.model.Budget
import it.wizzrich.finanze.domain.repository.BudgetRepository
import it.wizzrich.finanze.domain.repository.CategoryRepository
import it.wizzrich.finanze.domain.repository.IncomeRepository
import it.wizzrich.finanze.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

/**
 * Applica la ripartizione 50/30/20 sulle categorie uscita di primo livello.
 * Base = entrate del ciclo se > 0, altrimenti stipendio medio impostazioni.
 */
class ApplicaBudget503020 @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val calcolaCiclo: CalcolaCicloFinanziario,
    private val incomeRepository: IncomeRepository,
    private val categoryRepository: CategoryRepository,
    private val budgetRepository: BudgetRepository,
) {
    data class Risultato(
        val applicati: Int,
        val baseCents: Long,
        val messaggioErrore: String? = null,
    )

    suspend operator fun invoke(riferimento: LocalDate = LocalDate.now()): Risultato {
        val settings = settingsRepository.getImpostazioni()
        val ciclo = calcolaCiclo(settings.paydayDay, riferimento)
        val entrate = incomeRepository.osservaSommaNelPeriodo(ciclo.inizio, ciclo.fine).first()
        val base = when {
            entrate > 0L -> entrate
            (settings.stipendioMedioCents ?: 0L) > 0L -> settings.stipendioMedioCents!!
            else -> {
                return Risultato(
                    applicati = 0,
                    baseCents = 0L,
                    messaggioErrore = "Aggiungi un'entrata o lo stipendio medio per suggerire i budget.",
                )
            }
        }

        val categorie = categoryRepository.osservaCategorie().first()
        val parentsUscita = categorie.filter { it.perUscite && it.parentId == null }
        fun idsIn(nomi: Set<String>) =
            parentsUscita.filter { it.nome in nomi }.map { it.id }

        val bisogni = idsIn(NOMI_BISOGNI)
        val desideri = idsIn(NOMI_DESIDERI)
        val risparmio = idsIn(NOMI_RISPARMIO)
        if (bisogni.isEmpty() && desideri.isEmpty() && risparmio.isEmpty()) {
            return Risultato(0, base, "Nessuna categoria uscita disponibile.")
        }

        val limiti = BudgetCalcoli.ripartisci503020(base, bisogni, desideri, risparmio)
        val now = Instant.now()
        limiti.forEach { (categoryId, limite) ->
            budgetRepository.upsert(
                Budget(
                    categoryId = categoryId,
                    cicloInizio = ciclo.inizio,
                    cicloFine = ciclo.fine,
                    limiteCents = limite,
                    creatoIl = now,
                    aggiornatoIl = now,
                ),
            )
        }
        return Risultato(applicati = limiti.size, baseCents = base)
    }

    companion object {
        val NOMI_BISOGNI = setOf(
            "Casa", "Bollette", "Auto/Trasporti", "Cibo", "Spesa", "Salute", "Famiglia",
        )
        val NOMI_DESIDERI = setOf("Ristoranti", "Svago", "Abbonamenti")
        val NOMI_RISPARMIO = setOf("Risparmio")
    }
}
