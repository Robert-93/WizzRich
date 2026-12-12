package it.wizzrich.finanze.domain.usecase

import com.google.common.truth.Truth.assertThat
import it.wizzrich.finanze.domain.budget.BudgetCalcoli
import org.junit.Test

/**
 * Logica pura del riepilogo dashboard:
 * disponibile ciclo = entrate − spese;
 * disponibile oggi via BudgetCalcoli.
 */
class RiepilogoDashboardMathTest {

    @Test
    fun disponibile_positivo_quando_entrate_superano_spese() {
        val entrate = 200_000L
        val speso = 75_000L
        assertThat(entrate - speso).isEqualTo(125_000L)
    }

    @Test
    fun disponibile_negativo_quando_si_spende_oltre_le_entrate() {
        val entrate = 100_000L
        val speso = 150_000L
        assertThat(entrate - speso).isEqualTo(-50_000L)
    }

    @Test
    fun disponibile_zero_senza_movimenti() {
        assertThat(0L - 0L).isEqualTo(0L)
    }

    @Test
    fun disponibile_oggi_integra_fisse_e_risparmio() {
        val disponibileCiclo = 200_000L - 50_000L
        val safe = BudgetCalcoli.disponibileOggiCents(
            disponibileCents = disponibileCiclo,
            speseFisseInArrivoCents = 30_000L,
            quotaRisparmioCents = 20_000L,
            giorniRimanenti = 10,
        )
        assertThat(safe).isEqualTo(10_000L)
    }
}
