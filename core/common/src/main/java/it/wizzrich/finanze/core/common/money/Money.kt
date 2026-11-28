package it.wizzrich.finanze.core.common.money

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/**
 * Importo monetario in centesimi (Long). Mai Double/Float.
 * Esempio: €12,34 → Money(1234L)
 */
@JvmInline
value class Money(val cents: Long) : Comparable<Money> {

    operator fun plus(other: Money): Money = Money(cents + other.cents)
    operator fun minus(other: Money): Money = Money(cents - other.cents)
    operator fun unaryMinus(): Money = Money(-cents)
    operator fun times(moltiplicatore: Int): Money = Money(cents * moltiplicatore)
    operator fun times(moltiplicatore: Long): Money = Money(cents * moltiplicatore)

    override fun compareTo(other: Money): Int = cents.compareTo(other.cents)

    fun isZero(): Boolean = cents == 0L
    fun isPositive(): Boolean = cents > 0L
    fun isNegative(): Boolean = cents < 0L
    fun abs(): Money = Money(kotlin.math.abs(cents))

    /** Formattazione in euro stile italiano (es. € 1.234,56). */
    fun formatEuro(locale: Locale = Locale.ITALY): String {
        val formatter = NumberFormat.getCurrencyInstance(locale)
        formatter.currency = Currency.getInstance("EUR")
        return formatter.format(cents / 100.0)
    }

    companion object {
        val ZERO = Money(0L)

        /** Da euro interi (senza centesimi). */
        fun fromEuro(euro: Long): Money = Money(euro * 100)

        /**
         * Parsing semplice da stringa italiana: "1234,56" o "1.234,56".
         * Restituisce null se non valida.
         */
        fun parseItaliano(testo: String): Money? {
            val pulito = testo.trim()
                .replace("€", "")
                .replace("\\s".toRegex(), "")
                .replace(".", "")
                .replace(",", ".")
            if (pulito.isEmpty()) return null
            return try {
                val valore = pulito.toBigDecimal()
                Money(valore.movePointRight(2).setScale(0).toLong())
            } catch (_: NumberFormatException) {
                null
            }
        }
    }
}
