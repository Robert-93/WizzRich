package it.wizzrich.finanze.core.common.money

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MoneyTest {

    @Test
    fun somma_e_sottrazione() {
        val a = Money(1234L) // 12,34
        val b = Money(100L)  // 1,00
        assertThat((a + b).cents).isEqualTo(1334L)
        assertThat((a - b).cents).isEqualTo(1134L)
    }

    @Test
    fun fromEuro() {
        assertThat(Money.fromEuro(10).cents).isEqualTo(1000L)
    }

    @Test
    fun parseItaliano() {
        assertThat(Money.parseItaliano("12,34")!!.cents).isEqualTo(1234L)
        assertThat(Money.parseItaliano("1.234,56")!!.cents).isEqualTo(123456L)
        assertThat(Money.parseItaliano("")).isNull()
    }

    @Test
    fun formatEuro_contiene_simbolo() {
        val testo = Money(123456L).formatEuro()
        assertThat(testo).contains("1.234,56")
    }

    @Test
    fun abs_e_segno() {
        assertThat(Money(-500).abs().cents).isEqualTo(500L)
        assertThat(Money(-1).isNegative()).isTrue()
        assertThat(Money.ZERO.isZero()).isTrue()
    }
}
