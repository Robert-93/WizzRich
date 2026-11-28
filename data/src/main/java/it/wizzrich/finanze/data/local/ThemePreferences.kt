package it.wizzrich.finanze.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import it.wizzrich.finanze.domain.model.TemaPreferenza
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "ui_prefs")

@Singleton
class ThemePreferences @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore = context.applicationContext.themeDataStore

    private val keyTema = stringPreferencesKey("tema")
    private val keyOnboardingVisto = booleanPreferencesKey("onboarding_visto")

    fun osservaTema(): Flow<TemaPreferenza> = dataStore.data.map { prefs ->
        val raw = prefs[keyTema] ?: TemaPreferenza.SISTEMA.name
        runCatching { TemaPreferenza.valueOf(raw) }.getOrDefault(TemaPreferenza.SISTEMA)
    }

    suspend fun impostaTema(tema: TemaPreferenza) {
        dataStore.edit { it[keyTema] = tema.name }
    }

    fun osservaOnboardingVisto(): Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[keyOnboardingVisto] ?: false
    }

    suspend fun impostaOnboardingVisto(visto: Boolean) {
        dataStore.edit { it[keyOnboardingVisto] = visto }
    }
}
