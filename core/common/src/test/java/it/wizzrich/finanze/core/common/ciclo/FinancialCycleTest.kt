package it.wizzrich.finanze.core.common.ciclo

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class FinancialCycleTest {

    @Test
    fun ciclo_20_novembre_28_inizia_20_nov_finisce_19_dic() {
        val ciclo = FinancialCycle.of(LocalDate.of(2026, 11, 28), paydayDay = 20)
        assertThat(ciclo.inizio).isEqualTo(LocalDate.of(2026, 11, 20))
        assertThat(ciclo.fine).isEqualTo(LocalDate.of(2026, 12, 19))
    }

    @Test
    fun giorno_esatto_payday_appartiene_al_nuovo_ciclo() {
        val ciclo = FinancialCycle.of(LocalDate.of(2026, 11, 20), paydayDay = 20)
        assertThat(ciclo.inizio).isEqualTo(LocalDate.of(2026, 11, 20))
        assertThat(ciclo.fine).isEqualTo(LocalDate.of(2026, 12, 19))
    }

    @Test
    fun giorno_prima_del_payday_appartiene_al_ciclo_precedente() {
        val ciclo = FinancialCycle.of(LocalDate.of(2026, 11, 19), paydayDay = 20)
        assertThat(ciclo.inizio).isEqualTo(LocalDate.of(2026, 10, 20))
        assertThat(ciclo.fine).isEqualTo(LocalDate.of(2026, 11, 19))
    }

    @Test
    fun primo_del_mese_con_payday_20() {
        val ciclo = FinancialCycle.of(LocalDate.of(2026, 12, 1), paydayDay = 20)
        assertThat(ciclo.inizio).isEqualTo(LocalDate.of(2026, 11, 20))
        assertThat(ciclo.fine).isEqualTo(LocalDate.of(2026, 12, 19))
    }

    @Test
    fun payday_28_a_febbraio() {
        val ciclo = FinancialCycle.of(LocalDate.of(2026, 2, 15), paydayDay = 28)
        assertThat(ciclo.inizio).isEqualTo(LocalDate.of(2026, 1, 28))
        assertThat(ciclo.fine).isEqualTo(LocalDate.of(2026, 2, 27))
    }

    @Test
    fun payday_28_dal_28_febbraio() {
        // 2026 non è bisestile: 28 feb esiste
        val ciclo = FinancialCycle.of(LocalDate.of(2026, 2, 28), paydayDay = 28)
        assertThat(ciclo.inizio).isEqualTo(LocalDate.of(2026, 2, 28))
        assertThat(ciclo.fine).isEqualTo(LocalDate.of(2026, 3, 27))
    }

    @Test
    fun payday_invalido_lancia() {
        assertThrows(IllegalArgumentException::class.java) {
            FinancialCycle.of(LocalDate.of(2026, 11, 28), paydayDay = 29)
        }
        assertThrows(IllegalArgumentException::class.java) {
            FinancialCycle.of(LocalDate.of(2026, 11, 28), paydayDay = 0)
        }
    }

    @Test
    fun contiene_range_inclusivo() {
        val ciclo = FinancialCycle.of(LocalDate.of(2026, 11, 28), 20)
        assertThat(ciclo.contiene(LocalDate.of(2026, 11, 20))).isTrue()
        assertThat(ciclo.contiene(LocalDate.of(2026, 12, 19))).isTrue()
        assertThat(ciclo.contiene(LocalDate.of(2026, 11, 19))).isFalse()
        assertThat(ciclo.contiene(LocalDate.of(2026, 12, 20))).isFalse()
    }
}
