package it.wizzrich.finanze.domain.repository

import it.wizzrich.finanze.domain.model.Budget
import it.wizzrich.finanze.domain.model.Categoria
import it.wizzrich.finanze.domain.model.Conto
import it.wizzrich.finanze.domain.model.Debito
import it.wizzrich.finanze.domain.model.DatiOnboarding
import it.wizzrich.finanze.domain.model.Entrata
import it.wizzrich.finanze.domain.model.Impostazioni
import it.wizzrich.finanze.domain.model.Movimento
import it.wizzrich.finanze.domain.model.ObiettivoRisparmio
import it.wizzrich.finanze.domain.model.TemaPreferenza
import it.wizzrich.finanze.domain.model.TipoMovimento
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface SettingsRepository {
    fun osservaImpostazioni(): Flow<Impostazioni>
    suspend fun getImpostazioni(): Impostazioni
    suspend fun aggiornaPayday(giorno: Int)
    suspend fun aggiornaTema(tema: TemaPreferenza)
    suspend fun impostaOnboardingCompletato(completato: Boolean)
    suspend fun resetOnboardingSoft()
}

interface AccountRepository {
    fun osservaContiAttivi(): Flow<List<Conto>>
    suspend fun getPrimoAttivo(): Conto?
    suspend fun inserisci(conto: Conto): Long
    suspend fun inserisciTutti(conti: List<Conto>): List<Long>
    /** Restituisce un conto attivo, creandone uno «Contanti» se assente. */
    suspend fun assicuratiContoDefault(): Conto
}

interface CategoryRepository {
    fun osservaCategorie(): Flow<List<Categoria>>
    suspend fun countSistema(): Int
    suspend fun inserisci(categoria: Categoria): Long
    suspend fun eliminaNonSistema(id: Long): Boolean
}

interface DebtRepository {
    fun osservaDebiti(): Flow<List<Debito>>
    suspend fun inserisci(debito: Debito): Long
    suspend fun inserisciTutti(debiti: List<Debito>): List<Long>
}

interface SavingGoalRepository {
    fun osservaObiettivi(): Flow<List<ObiettivoRisparmio>>
    suspend fun inserisci(obiettivo: ObiettivoRisparmio): Long
}

interface OnboardingRepository {
    suspend fun completa(dati: DatiOnboarding)
    suspend fun salta(paydayDay: Int = 20)
}

interface TransactionRepository {
    fun osservaNelPeriodo(inizio: LocalDate, fine: LocalDate): Flow<List<Movimento>>
    fun osservaUsciteNelPeriodo(inizio: LocalDate, fine: LocalDate): Flow<List<Movimento>>
    fun osservaSommaPerTipoNelPeriodo(
        tipo: TipoMovimento,
        inizio: LocalDate,
        fine: LocalDate,
    ): Flow<Long>
    suspend fun inserisci(movimento: Movimento): Long
    suspend fun elimina(id: Long)
}

interface IncomeRepository {
    fun osservaNelPeriodo(inizio: LocalDate, fine: LocalDate): Flow<List<Entrata>>
    fun osservaSommaNelPeriodo(inizio: LocalDate, fine: LocalDate): Flow<Long>
    suspend fun inserisci(entrata: Entrata): Long
    suspend fun elimina(id: Long)
}

interface BudgetRepository {
    fun osservaNelCiclo(cicloInizio: LocalDate): Flow<List<Budget>>
    suspend fun getPerCategoriaNelCiclo(categoryId: Long, cicloInizio: LocalDate): Budget?
    suspend fun upsert(budget: Budget): Long
    suspend fun elimina(id: Long)
}
