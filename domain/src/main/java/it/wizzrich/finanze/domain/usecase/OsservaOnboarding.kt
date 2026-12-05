package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.domain.model.Impostazioni
import it.wizzrich.finanze.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class OsservaOnboarding @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<Boolean> =
        settingsRepository.osservaImpostazioni().map { it.onboardingCompletato }

    fun osservaImpostazioni(): Flow<Impostazioni> =
        settingsRepository.osservaImpostazioni()
}
