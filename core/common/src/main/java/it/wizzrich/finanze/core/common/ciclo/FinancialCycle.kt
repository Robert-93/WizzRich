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

    /** Prossimo giorno di accredito = inizio del ciclo successivo. */
    fun prossimoPayday(): LocalDate = inizio.plusMonths(1)

    /** Giorni rimanenti fino al prossimo payday (0 se oggi è payday del ciclo successivo). */
    fun giorniAlProssimoPayday(oggi: LocalDate = LocalDate.now()): Int {
        val prossimo = prossimoPayday()
        val giorni = java.time.temporal.ChronoUnit.DAYS.between(oggi, prossimo).toInt()
        return giorni.coerceAtLeast(0)
    }

    companion object {
        const val PAYDAY_DEFAULT = 20
        const val PAYDAY_MIN = 1
        const val PAYDAY_MAX = 28

        fun validaPayday(giorno: Int): Boolean =
            giorno in PAYDAY_MIN..PAYDAY_MAX

        /** Stesso intervallo di [validaPayday]: usato anche per giorno addebito mutuo/finanziamenti. */
        fun validaGiornoDelMese(giorno: Int): Boolean = validaPayday(giorno)

        /**
         * Interpreta l'input utente di un giorno del mese (1–28).
         * Restituisce null se vuoto, non numerico o fuori intervallo (es. 29–31).
         */
        fun parseGiornoDelMese(testo: String): Int? =
            testo.trim().toIntOrNull()?.takeIf(::validaGiornoDelMese)

        /** Tiene solo cifre, max 2 caratteri — permette campo vuoto durante la digitazione. */
        fun filtraInputGiorno(testo: String): String =
            testo.filter { it.isDigit() }.take(2)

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
