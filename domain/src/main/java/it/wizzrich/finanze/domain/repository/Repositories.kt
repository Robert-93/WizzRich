package it.wizzrich.finanze.domain.repository

import it.wizzrich.finanze.domain.model.Conto
import it.wizzrich.finanze.domain.model.Categoria
import it.wizzrich.finanze.domain.model.Debito
import it.wizzrich.finanze.domain.model.DatiOnboarding
import it.wizzrich.finanze.domain.model.Impostazioni
import it.wizzrich.finanze.domain.model.ObiettivoRisparmio
import it.wizzrich.finanze.domain.model.TemaPreferenza
import kotlinx.coroutines.flow.Flow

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
    suspend fun inserisci(conto: Conto): Long
    suspend fun inserisciTutti(conti: List<Conto>): List<Long>
}

interface CategoryRepository {
    fun osservaCategorie(): Flow<List<Categoria>>
    suspend fun countSistema(): Int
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
