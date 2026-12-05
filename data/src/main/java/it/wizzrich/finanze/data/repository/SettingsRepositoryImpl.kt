package it.wizzrich.finanze.data.repository

import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import it.wizzrich.finanze.core.database.dao.SettingsDao
import it.wizzrich.finanze.core.database.entity.SettingsEntity
import it.wizzrich.finanze.data.local.ThemePreferences
import it.wizzrich.finanze.data.mapper.toDomain
import it.wizzrich.finanze.data.mapper.toEntity
import it.wizzrich.finanze.domain.model.Impostazioni
import it.wizzrich.finanze.domain.model.TemaPreferenza
import it.wizzrich.finanze.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDao: SettingsDao,
    private val themePreferences: ThemePreferences,
) : SettingsRepository {

    override fun osservaImpostazioni(): Flow<Impostazioni> =
        settingsDao.osserva().map { entity ->
            (entity ?: SettingsEntity()).toDomain()
        }

    override suspend fun getImpostazioni(): Impostazioni =
        (settingsDao.get() ?: SettingsEntity().also { settingsDao.upsert(it) }).toDomain()

    override suspend fun aggiornaPayday(giorno: Int) {
        require(FinancialCycle.validaPayday(giorno))
        val current = getImpostazioni().copy(paydayDay = giorno)
        settingsDao.upsert(current.toEntity())
    }

    override suspend fun aggiornaTema(tema: TemaPreferenza) {
        val current = getImpostazioni().copy(tema = tema)
        settingsDao.upsert(current.toEntity())
        themePreferences.impostaTema(tema)
    }

    override suspend fun impostaOnboardingCompletato(completato: Boolean) {
        val current = getImpostazioni().copy(onboardingCompletato = completato)
        settingsDao.upsert(current.toEntity())
    }

    override suspend fun resetOnboardingSoft() {
        val current = getImpostazioni().copy(onboardingCompletato = false)
        settingsDao.upsert(current.toEntity())
        themePreferences.impostaOnboardingVisto(false)
    }
}
