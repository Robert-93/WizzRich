package it.wizzrich.finanze.domain.model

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
