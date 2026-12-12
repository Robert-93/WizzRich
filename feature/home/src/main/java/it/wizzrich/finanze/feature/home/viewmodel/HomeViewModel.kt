package it.wizzrich.finanze.feature.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import it.wizzrich.finanze.core.common.money.Money
import it.wizzrich.finanze.domain.usecase.CalcolaRiepilogoDashboard
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class HomeUiState(
    val cicloLabel: String = "",
    val onboardingCompletato: Boolean = true,
    val nomeUtente: String? = null,
    val disponibileLabel: String = Money.ZERO.formatEuro(),
    val spesoLabel: String = Money.ZERO.formatEuro(),
    val entrateLabel: String = Money.ZERO.formatEuro(),
    val giorniAlProssimoPayday: Int = 0,
    val prossimoPaydayLabel: String = "",
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    calcolaRiepilogo: CalcolaRiepilogoDashboard,
) : ViewModel() {

    private val paydayFmt = DateTimeFormatter.ofPattern("d MMMM", Locale.ITALIAN)

    val state: StateFlow<HomeUiState> = calcolaRiepilogo()
        .map { r ->
            HomeUiState(
                cicloLabel = r.cicloLabel,
                onboardingCompletato = r.onboardingCompletato,
                nomeUtente = r.nomeUtente,
                disponibileLabel = Money(r.disponibileCents).formatEuro(),
                spesoLabel = Money(r.spesoCents).formatEuro(),
                entrateLabel = Money(r.entrateCents).formatEuro(),
                giorniAlProssimoPayday = r.giorniAlProssimoPayday,
                prossimoPaydayLabel = r.prossimoPayday.format(paydayFmt),
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            HomeUiState(
                cicloLabel = FinancialCycle.of(LocalDate.now(), 20).formatRangeItaliano(),
            ),
        )
}
