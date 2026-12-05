package it.wizzrich.finanze.core.database.security

import androidx.sqlite.db.SupportSQLiteOpenHelper

/**
 * Astrazione per la factory di apertura DB.
 * In Fase 1: plaintext (Room default / FrameworkSQLiteOpenHelperFactory).
 * In Fase 8: implementazione SQLCipher senza cambiare i call-site.
 */
fun interface DatabaseOpenHelperFactoryProvider {
    fun create(): SupportSQLiteOpenHelper.Factory?
}

/** Provider plaintext: restituisce null → Room usa la factory di default. */
class PlaintextDatabaseOpenHelperFactoryProvider : DatabaseOpenHelperFactoryProvider {
    override fun create(): SupportSQLiteOpenHelper.Factory? = null
}
