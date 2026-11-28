package it.wizzrich.finanze.data.repository

import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import it.wizzrich.finanze.core.database.dao.AccountDao
import it.wizzrich.finanze.core.database.dao.DebtDao
import it.wizzrich.finanze.core.database.dao.SavingGoalDao
import it.wizzrich.finanze.core.database.dao.SettingsDao
import it.wizzrich.finanze.core.database.entity.SettingsEntity
import it.wizzrich.finanze.data.mapper.toEntity
import it.wizzrich.finanze.domain.model.DatiOnboarding
import it.wizzrich.finanze.data.local.ThemePreferences
import it.wizzrich.finanze.domain.repository.OnboardingRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OnboardingRepositoryImpl @Inject constructor(
    private val settingsDao: SettingsDao,
    private val accountDao: AccountDao,
    private val debtDao: DebtDao,
    private val savingGoalDao: SavingGoalDao,
    private val themePreferences: ThemePreferences,
) : OnboardingRepository {

    override suspend fun completa(dati: DatiOnboarding) {
        require(FinancialCycle.validaPayday(dati.paydayDay))
        val existing = settingsDao.get() ?: SettingsEntity()
        settingsDao.upsert(
            existing.copy(
                paydayDay = dati.paydayDay,
                stipendioMedioCents = dati.stipendioMedioCents,
                onboardingCompletato = dati.completato,
            ),
        )
        if (dati.conti.isNotEmpty()) {
            accountDao.insertAll(dati.conti.map { it.copy(id = 0).toEntity() })
        }
        if (dati.debiti.isNotEmpty()) {
            debtDao.insertAll(dati.debiti.map { it.copy(id = 0).toEntity() })
        }
        dati.obiettivo?.let { savingGoalDao.insert(it.copy(id = 0).toEntity()) }
        themePreferences.impostaOnboardingVisto(true)
    }

    override suspend fun salta(paydayDay: Int) {
        require(FinancialCycle.validaPayday(paydayDay))
        val existing = settingsDao.get() ?: SettingsEntity()
        settingsDao.upsert(
            existing.copy(
                paydayDay = paydayDay,
                onboardingCompletato = false,
            ),
        )
        themePreferences.impostaOnboardingVisto(true)
    }
}

