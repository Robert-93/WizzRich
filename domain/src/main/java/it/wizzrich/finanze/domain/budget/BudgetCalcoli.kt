package it.wizzrich.finanze.domain.budget

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.ceil

/**
 * Logica pura budget / previsioni (Fase 3). Tutti gli importi in centesimi.
 *
 * Assunzioni documentate in `docs/piano-fase-3.md`.
 */
object BudgetCalcoli {

    const val SOGLIA_ATTENZIONE = 0.80
    const val SOGLIA_SUPERATO = 1.00

    /** Giorni inclusivi tra [inizio] e [fine], minimo 1. */
    fun giorniInclusivi(inizio: LocalDate, fine: LocalDate): Int {
        if (fine.isBefore(inizio)) return 1
        return (ChronoUnit.DAYS.between(inizio, fine).toInt() + 1).coerceAtLeast(1)
    }

    /**
     * Spesa giornaliera sicura =
     * (disponibile − speseFisseInArrivo − quotaRisparmio) / giorniRimanenti.
     * Può essere negativa se già oltre budget «libero».
     */
    fun disponibileOggiCents(
        disponibileCents: Long,
        speseFisseInArrivoCents: Long,
        quotaRisparmioCents: Long,
        giorniRimanenti: Int,
    ): Long {
        val giorni = giorniRimanenti.coerceAtLeast(1)
        val fondiLiberi = disponibileCents - speseFisseInArrivoCents - quotaRisparmioCents
        return fondiLiberi / giorni
    }

    /**
     * Previsione saldo a fine ciclo al ritmo attuale di spesa.
     * spesoPrevisto = speso / giorniTrascorsi × giorniCiclo
     * saldoPrevisto = entrate − spesoPrevisto
     */
    fun previsioneFineCicloCents(
        entrateCents: Long,
        spesoCents: Long,
        giorniTrascorsi: Int,
        giorniCiclo: Int,
    ): Long {
        val trascorsi = giorniTrascorsi.coerceAtLeast(1)
        val ciclo = giorniCiclo.coerceAtLeast(1)
        val spesoPrevisto = spesoCents * ciclo / trascorsi
        return entrateCents - spesoPrevisto
    }

    /** Percentuale speso/limite (0 se limite 0). */
    fun percentualeUsata(spesoCents: Long, limiteCents: Long): Double {
        if (limiteCents <= 0L) return 0.0
        return spesoCents.toDouble() / limiteCents.toDouble()
    }

    fun livelloAlert(percentuale: Double): LivelloAlertBudget {
        return when {
            percentuale >= SOGLIA_SUPERATO -> LivelloAlertBudget.SUPERATO
            percentuale >= SOGLIA_ATTENZIONE -> LivelloAlertBudget.ATTENZIONE
            else -> LivelloAlertBudget.OK
        }
    }

    /**
     * Quota ciclo per un obiettivo: ceil((obiettivo − accumulato) / mesiRimanenti).
     * Senza data obiettivo → 0.
     */
    fun quotaRisparmioObiettivoCents(
        obiettivoCents: Long,
        accumulatoCents: Long,
        dataObiettivo: LocalDate?,
        riferimento: LocalDate,
        completato: Boolean,
    ): Long {
        if (completato) return 0L
        val rimanente = (obiettivoCents - accumulatoCents).coerceAtLeast(0L)
        if (rimanente == 0L) return 0L
        val fine = dataObiettivo ?: return 0L
        val mesi = ChronoUnit.MONTHS.between(riferimento.withDayOfMonth(1), fine.withDayOfMonth(1))
            .toInt()
            .coerceAtLeast(1)
        return ceil(rimanente.toDouble() / mesi).toLong()
    }

    /**
     * Somma rate di debiti attivi il cui giorno di addebito cade in [oggi, cicloFine]
     * all’interno del ciclo [cicloInizio, cicloFine].
     */
    fun speseFisseDebitiInArrivoCents(
        rateAttive: List<RataDebitoInCiclo>,
        oggi: LocalDate,
        cicloInizio: LocalDate,
        cicloFine: LocalDate,
    ): Long {
        return rateAttive.sumOf { rata ->
            val dataAddebito = dataAddebitoNelCiclo(rata.giornoAddebito, cicloInizio, cicloFine)
                ?: return@sumOf 0L
            if (!dataAddebito.isBefore(oggi) && !dataAddebito.isAfter(cicloFine)) {
                rata.rataCents
            } else {
                0L
            }
        }
    }

    /**
     * Calcola la data di addebito nel ciclo: se giornoAddebito >= payday (inizio.day)
     * cade nel mese di inizio, altrimenti nel mese di fine.
     */
    fun dataAddebitoNelCiclo(
        giornoAddebito: Int,
        cicloInizio: LocalDate,
        cicloFine: LocalDate,
    ): LocalDate? {
        if (giornoAddebito !in 1..28) return null
        val candidatoInizio = runCatching {
            LocalDate.of(cicloInizio.year, cicloInizio.month, giornoAddebito)
        }.getOrNull()
        if (candidatoInizio != null &&
            !candidatoInizio.isBefore(cicloInizio) &&
            !candidatoInizio.isAfter(cicloFine)
        ) {
            return candidatoInizio
        }
        val candidatoFine = runCatching {
            LocalDate.of(cicloFine.year, cicloFine.month, giornoAddebito)
        }.getOrNull()
        if (candidatoFine != null &&
            !candidatoFine.isBefore(cicloInizio) &&
            !candidatoFine.isAfter(cicloFine)
        ) {
            return candidatoFine
        }
        return null
    }

    /**
     * Ripartizione 50/30/20: restituisce limite per categoria (id → cents).
     * Quote residue per arrotondamento vanno all’ultima categoria del bucket.
     */
    fun ripartisci503020(
        baseCents: Long,
        bisogniIds: List<Long>,
        desideriIds: List<Long>,
        risparmioIds: List<Long>,
    ): Map<Long, Long> {
        if (baseCents <= 0L) return emptyMap()
        val bisogniTot = baseCents * 50 / 100
        val desideriTot = baseCents * 30 / 100
        val risparmioTot = baseCents - bisogniTot - desideriTot
        return buildMap {
            putAll(ripartisciEquo(bisogniTot, bisogniIds))
            putAll(ripartisciEquo(desideriTot, desideriIds))
            putAll(ripartisciEquo(risparmioTot, risparmioIds))
        }
    }

    fun ripartisciEquo(totaleCents: Long, ids: List<Long>): Map<Long, Long> {
        if (ids.isEmpty() || totaleCents <= 0L) return emptyMap()
        val n = ids.size
        val base = totaleCents / n
        val resto = totaleCents - base * n
        return ids.mapIndexed { index, id ->
            id to (base + if (index == n - 1) resto else 0L)
        }.toMap()
    }
}

enum class LivelloAlertBudget { OK, ATTENZIONE, SUPERATO }

data class RataDebitoInCiclo(
    val giornoAddebito: Int,
    val rataCents: Long,
)
