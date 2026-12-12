package it.wizzrich.finanze.domain.model

import it.wizzrich.finanze.domain.budget.LivelloAlertBudget
import java.time.Instant
import java.time.LocalDate

enum class TipoConto { CONTO_CORRENTE, CARTA, CONTANTI, RISPARMIO, ALTRO }

enum class TipoDebito { MUTUO, FINANZIAMENTO, PRESTITO_PICCOLO, CARTA_RATEALE, ALTRO }

enum class StatoDebito { ATTIVO, ESTINTO, SOSPESO }

enum class TipoObiettivo { FONDO_EMERGENZA, VACANZA, AUTO, ALTRO }

enum class TemaPreferenza { SISTEMA, CHIARO, SCURO }

data class Impostazioni(
    val paydayDay: Int = 20,
    val stipendioMedioCents: Long? = null,
    val valuta: String = "EUR",
    val onboardingCompletato: Boolean = false,
    val tema: TemaPreferenza = TemaPreferenza.SISTEMA,
    val biometriaAbilitata: Boolean = false,
    val notificheMaxAlGiorno: Int = 2,
    val budgetMetodo: String = "50_30_20",
    val nomeUtente: String? = null,
)

data class Conto(
    val id: Long = 0,
    val nome: String,
    val tipo: TipoConto,
    val saldoInizialeCents: Long = 0,
    val coloreHex: String? = null,
    val icona: String? = null,
    val inclusoInNetWorth: Boolean = true,
    val archiviato: Boolean = false,
)

data class Categoria(
    val id: Long = 0,
    val nome: String,
    val parentId: Long? = null,
    val icona: String? = null,
    val coloreHex: String? = null,
    val perUscite: Boolean = true,
    val perEntrate: Boolean = false,
    val sistema: Boolean = false,
    val ordine: Int = 0,
)

data class Debito(
    val id: Long = 0,
    val nome: String,
    val tipo: TipoDebito,
    val banca: String? = null,
    val importoInizialeCents: Long = 0,
    val residuoCents: Long,
    val tanBps: Int = 0,
    val taegBps: Int? = null,
    val rataCents: Long,
    val dataInizio: LocalDate = LocalDate.now(),
    val dataFinePrevista: LocalDate? = null,
    val giornoAddebito: Int,
    val accountAddebitoId: Long? = null,
    val stato: StatoDebito = StatoDebito.ATTIVO,
    val note: String? = null,
)

data class ObiettivoRisparmio(
    val id: Long = 0,
    val nome: String,
    val tipo: TipoObiettivo,
    val obiettivoCents: Long,
    val accumulatoCents: Long = 0,
    val dataObiettivo: LocalDate? = null,
    val priorita: Int = 1,
    val accountId: Long? = null,
    val completato: Boolean = false,
)

/** Dati raccolti durante l'onboarding per il salvataggio atomico. */
data class DatiOnboarding(
    val paydayDay: Int,
    val stipendioMedioCents: Long?,
    val conti: List<Conto>,
    val debiti: List<Debito>,
    val obiettivo: ObiettivoRisparmio?,
    val completato: Boolean,
)

enum class TipoMovimento { USCITA, ENTRATA, TRASFERIMENTO }

enum class TipoSpesa { FISSA, VARIABILE, IMPULSIVA }

enum class TipoEntrata { STIPENDIO, EXTRA, ALTRO }

data class Movimento(
    val id: Long = 0,
    val accountId: Long,
    val categoryId: Long? = null,
    val tipo: TipoMovimento,
    val importoCents: Long,
    val data: LocalDate,
    val nota: String? = null,
    val tipoSpesa: TipoSpesa? = null,
    val recurringRuleId: Long? = null,
    val transferPeerId: Long? = null,
    val creatoIl: Instant = Instant.now(),
    val aggiornatoIl: Instant = Instant.now(),
)

data class Entrata(
    val id: Long = 0,
    val accountId: Long,
    val tipo: TipoEntrata,
    val importoCents: Long,
    val dataAccredito: LocalDate,
    val cicloInizio: LocalDate,
    val nota: String? = null,
    val transactionId: Long? = null,
    val creatoIl: Instant = Instant.now(),
    val aggiornatoIl: Instant = Instant.now(),
)

/** Riepilogo base della dashboard sul ciclo corrente. */
data class RiepilogoDashboard(
    val cicloInizio: LocalDate,
    val cicloFine: LocalDate,
    val cicloLabel: String,
    val paydayDay: Int,
    val entrateCents: Long,
    val spesoCents: Long,
    val disponibileCents: Long,
    /** Spesa giornaliera sicura (Fase 3). */
    val disponibileOggiCents: Long = 0,
    val previsioneFineCicloCents: Long = 0,
    val prossimoPayday: LocalDate,
    val giorniAlProssimoPayday: Int,
    val onboardingCompletato: Boolean,
    val nomeUtente: String?,
)

/** Budget di una categoria (o totale se categoryId null) per un ciclo. */
data class Budget(
    val id: Long = 0,
    val categoryId: Long? = null,
    val cicloInizio: LocalDate,
    val cicloFine: LocalDate,
    val limiteCents: Long,
    val creatoIl: Instant = Instant.now(),
    val aggiornatoIl: Instant = Instant.now(),
)

data class VoceBudgetCategoria(
    val categoryId: Long,
    val categoriaNome: String,
    val limiteCents: Long?,
    val spesoCents: Long,
    val percentuale: Double,
    val livello: LivelloAlertBudget,
)

data class AlertBudget(
    val categoryId: Long,
    val categoriaNome: String,
    val percentuale: Double,
    val livello: LivelloAlertBudget,
    val messaggio: String,
)

/** Riepilogo completo budget + previsioni sul ciclo corrente. */
data class RiepilogoBudget(
    val cicloInizio: LocalDate,
    val cicloFine: LocalDate,
    val cicloLabel: String,
    val paydayDay: Int,
    val entrateCents: Long,
    val spesoCents: Long,
    val disponibileCicloCents: Long,
    val speseFisseInArrivoCents: Long,
    val quotaRisparmioCents: Long,
    val giorniRimanenti: Int,
    val disponibileOggiCents: Long,
    val previsioneFineCicloCents: Long,
    val voci: List<VoceBudgetCategoria>,
    val alert: List<AlertBudget>,
    val stipendioMedioCents: Long?,
)
