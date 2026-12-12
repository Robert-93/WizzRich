package it.wizzrich.finanze.domain.budget

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDate

class BudgetCalcoliTest {

    @Test
    fun disponibileOggi_formula_base() {
        // (1000 − 200 − 100) / 7 = 100
        val safe = BudgetCalcoli.disponibileOggiCents(
            disponibileCents = 100_000L,
            speseFisseInArrivoCents = 20_000L,
            quotaRisparmioCents = 10_000L,
            giorniRimanenti = 7,
        )
        assertThat(safe).isEqualTo(10_000L)
    }

    @Test
    fun disponibileOggi_puo_essere_negativo() {
        val safe = BudgetCalcoli.disponibileOggiCents(
            disponibileCents = 10_000L,
            speseFisseInArrivoCents = 50_000L,
            quotaRisparmioCents = 0L,
            giorniRimanenti = 5,
        )
        assertThat(safe).isEqualTo(-8_000L)
    }

    @Test
    fun previsione_positivo_se_ritmo_sotto_entrate() {
        // speso 100 in 10 giorni → ritmo 10/giorno; ciclo 30 → previsto 300; entrate 500 → +200
        val saldo = BudgetCalcoli.previsioneFineCicloCents(
            entrateCents = 50_000L,
            spesoCents = 10_000L,
            giorniTrascorsi = 10,
            giorniCiclo = 30,
        )
        assertThat(saldo).isEqualTo(20_000L)
    }

    @Test
    fun previsione_negativo_se_ritmo_alto() {
        val saldo = BudgetCalcoli.previsioneFineCicloCents(
            entrateCents = 30_000L,
            spesoCents = 20_000L,
            giorniTrascorsi = 10,
            giorniCiclo = 30,
        )
        assertThat(saldo).isEqualTo(-30_000L)
    }

    @Test
    fun alert_soglie_80_e_100() {
        assertThat(BudgetCalcoli.livelloAlert(0.79)).isEqualTo(LivelloAlertBudget.OK)
        assertThat(BudgetCalcoli.livelloAlert(0.80)).isEqualTo(LivelloAlertBudget.ATTENZIONE)
        assertThat(BudgetCalcoli.livelloAlert(1.00)).isEqualTo(LivelloAlertBudget.SUPERATO)
        assertThat(BudgetCalcoli.livelloAlert(1.20)).isEqualTo(LivelloAlertBudget.SUPERATO)
    }

    @Test
    fun quota_risparmio_con_data_obiettivo() {
        val oggi = LocalDate.of(2026, 3, 20)
        val quota = BudgetCalcoli.quotaRisparmioObiettivoCents(
            obiettivoCents = 120_000L,
            accumulatoCents = 0L,
            dataObiettivo = LocalDate.of(2026, 9, 20),
            riferimento = oggi,
            completato = false,
        )
        // marzo→settembre = 6 mesi → 20000
        assertThat(quota).isEqualTo(20_000L)
    }

    @Test
    fun quota_risparmio_senza_data_e_zero() {
        val quota = BudgetCalcoli.quotaRisparmioObiettivoCents(
            obiettivoCents = 100_000L,
            accumulatoCents = 0L,
            dataObiettivo = null,
            riferimento = LocalDate.of(2026, 3, 20),
            completato = false,
        )
        assertThat(quota).isEqualTo(0L)
    }

    @Test
    fun spese_fisse_debiti_solo_giorni_futuri_nel_ciclo() {
        val cicloInizio = LocalDate.of(2026, 3, 20)
        val cicloFine = LocalDate.of(2026, 4, 19)
        val oggi = LocalDate.of(2026, 3, 25)
        val totale = BudgetCalcoli.speseFisseDebitiInArrivoCents(
            rateAttive = listOf(
                RataDebitoInCiclo(giornoAddebito = 22, rataCents = 10_000L), // già passato
                RataDebitoInCiclo(giornoAddebito = 1, rataCents = 50_000L), // 1 aprile, futuro
                RataDebitoInCiclo(giornoAddebito = 28, rataCents = 5_000L), // 28 marzo, futuro
            ),
            oggi = oggi,
            cicloInizio = cicloInizio,
            cicloFine = cicloFine,
        )
        assertThat(totale).isEqualTo(55_000L)
    }

    @Test
    fun ripartisci_503020_somme_corrette() {
        val map = BudgetCalcoli.ripartisci503020(
            baseCents = 100_000L,
            bisogniIds = listOf(1L, 2L),
            desideriIds = listOf(3L),
            risparmioIds = listOf(4L),
        )
        assertThat(map.values.sum()).isEqualTo(100_000L)
        assertThat(map[1]!! + map[2]!!).isEqualTo(50_000L)
        assertThat(map[3]).isEqualTo(30_000L)
        assertThat(map[4]).isEqualTo(20_000L)
    }

    @Test
    fun giorni_inclusivi() {
        assertThat(
            BudgetCalcoli.giorniInclusivi(
                LocalDate.of(2026, 3, 20),
                LocalDate.of(2026, 4, 19),
            ),
        ).isEqualTo(31)
    }
}
