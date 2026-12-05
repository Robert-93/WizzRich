package it.wizzrich.finanze.core.common.ciclo

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Ciclo finanziario: dal giorno [paydayDay] al giorno precedente del mese successivo.
 * Default: 20 → 19.
 */
data class FinancialCycle(
    val inizio: LocalDate,
    val fine: LocalDate,
    val paydayDay: Int,
) {
    fun contiene(data: LocalDate): Boolean =
        !data.isBefore(inizio) && !data.isAfter(fine)

    fun formatRangeItaliano(locale: Locale = Locale.ITALIAN): String {
        val fmt = DateTimeFormatter.ofPattern("d MMM", locale)
        return "Ciclo ${inizio.format(fmt)} – ${fine.format(fmt)}"
    }

    companion object {
        const val PAYDAY_DEFAULT = 20
        const val PAYDAY_MIN = 1
        const val PAYDAY_MAX = 28

        fun validaPayday(giorno: Int): Boolean =
            giorno in PAYDAY_MIN..PAYDAY_MAX

        /**
         * Calcola il ciclo che contiene [riferimento] dato [paydayDay].
         *
         * Se giorno(riferimento) >= paydayDay → inizio = stesso mese, giorno payday.
         * Altrimenti → inizio = mese precedente, giorno payday.
         * fine = inizio + 1 mese − 1 giorno.
         */
        fun of(riferimento: LocalDate, paydayDay: Int): FinancialCycle {
            require(validaPayday(paydayDay)) {
                "paydayDay deve essere tra $PAYDAY_MIN e $PAYDAY_MAX, ricevuto: $paydayDay"
            }
            val inizio = if (riferimento.dayOfMonth >= paydayDay) {
                LocalDate.of(riferimento.year, riferimento.month, paydayDay)
            } else {
                LocalDate.of(riferimento.year, riferimento.month, paydayDay).minusMonths(1)
            }
            val fine = inizio.plusMonths(1).minusDays(1)
            return FinancialCycle(inizio = inizio, fine = fine, paydayDay = paydayDay)
        }
    }
}
