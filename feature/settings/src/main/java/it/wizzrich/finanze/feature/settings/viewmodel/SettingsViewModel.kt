package it.wizzrich.finanze.feature.settings.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import it.wizzrich.finanze.domain.model.TemaPreferenza
import it.wizzrich.finanze.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val paydayDay: Int = FinancialCycle.PAYDAY_DEFAULT,
    val stipendioMedioCents: Long? = null,
    val tema: TemaPreferenza = TemaPreferenza.SISTEMA,
    val onboardingCompletato: Boolean = false,
    val messaggio: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val messaggio = MutableStateFlow<String?>(null)

    val state: StateFlow<SettingsUiState> = combine(
        settingsRepository.osservaImpostazioni(),
        messaggio,
    ) { settings, msg ->
        SettingsUiState(
            paydayDay = settings.paydayDay,
            stipendioMedioCents = settings.stipendioMedioCents,
            tema = settings.tema,
            onboardingCompletato = settings.onboardingCompletato,
            messaggio = msg,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun aggiornaPayday(giorno: Int) {
        viewModelScope.launch {
            try {
                settingsRepository.aggiornaPayday(giorno)
                messaggio.value = "Giorno accredito aggiornato"
            } catch (t: Throwable) {
                messaggio.value = t.message
            }
        }
    }

    fun aggiornaTema(tema: TemaPreferenza) {
        viewModelScope.launch {
            settingsRepository.aggiornaTema(tema)
            messaggio.value = "Tema aggiornato"
        }
    }

    fun ripetiOnboarding() {
        viewModelScope.launch {
            settingsRepository.resetOnboardingSoft()
            messaggio.value = "Onboarding da ripetere al prossimo avvio"
        }
    }
}
