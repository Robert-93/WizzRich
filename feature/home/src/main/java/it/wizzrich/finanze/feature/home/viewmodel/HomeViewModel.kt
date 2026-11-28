package it.wizzrich.finanze.feature.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import it.wizzrich.finanze.domain.repository.SettingsRepository
import it.wizzrich.finanze.domain.usecase.CalcolaCicloFinanziario
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

data class HomeUiState(
    val cicloLabel: String = "",
    val onboardingCompletato: Boolean = true,
    val nomeUtente: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    calcolaCiclo: CalcolaCicloFinanziario,
) : ViewModel() {

    val state: StateFlow<HomeUiState> = settingsRepository.osservaImpostazioni()
        .map { settings ->
            val ciclo = calcolaCiclo(settings.paydayDay, LocalDate.now())
            HomeUiState(
                cicloLabel = ciclo.formatRangeItaliano(),
                onboardingCompletato = settings.onboardingCompletato,
                nomeUtente = settings.nomeUtente,
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            HomeUiState(cicloLabel = FinancialCycle.of(LocalDate.now(), 20).formatRangeItaliano()),
        )
}
