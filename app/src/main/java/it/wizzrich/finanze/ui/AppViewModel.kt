package it.wizzrich.finanze.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.wizzrich.finanze.data.local.ThemePreferences
import it.wizzrich.finanze.domain.model.TemaPreferenza
import it.wizzrich.finanze.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AppNavState(
    val pronto: Boolean = false,
    val mostraOnboarding: Boolean = true,
)

@HiltViewModel
class AppViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    themePreferences: ThemePreferences,
) : ViewModel() {

    val navState: StateFlow<AppNavState> = combine(
        settingsRepository.osservaImpostazioni(),
        themePreferences.osservaOnboardingVisto(),
    ) { settings, visto ->
        AppNavState(
            pronto = true,
            // Mostra onboarding solo al primo avvio (o dopo "ripeti onboarding")
            mostraOnboarding = !visto && !settings.onboardingCompletato,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppNavState())

    val tema: StateFlow<TemaPreferenza> = themePreferences.osservaTema()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TemaPreferenza.SISTEMA)
}
