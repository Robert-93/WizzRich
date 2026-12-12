package it.wizzrich.finanze.feature.transactions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import it.wizzrich.finanze.core.common.money.Money
import it.wizzrich.finanze.domain.model.Entrata
import it.wizzrich.finanze.domain.model.TipoEntrata
import it.wizzrich.finanze.domain.repository.SettingsRepository
import it.wizzrich.finanze.domain.usecase.CalcolaCicloFinanziario
import it.wizzrich.finanze.domain.usecase.OsservaEntrateNelCiclo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class EntrataListaItem(
    val id: Long,
    val importoLabel: String,
    val tipoLabel: String,
    val dataLabel: String,
    val nota: String?,
)

data class EntrateUiState(
    val cicloLabel: String = "",
    val totaleLabel: String = Money.ZERO.formatEuro(),
    val voci: List<EntrataListaItem> = emptyList(),
)

@HiltViewModel
class EntrateViewModel @Inject constructor(
    osservaEntrate: OsservaEntrateNelCiclo,
    settingsRepository: SettingsRepository,
    calcolaCiclo: CalcolaCicloFinanziario,
) : ViewModel() {

    private val dateFmt = DateTimeFormatter.ofPattern("d MMM", Locale.ITALIAN)

    val state: StateFlow<EntrateUiState> = combine(
        osservaEntrate(),
        settingsRepository.osservaImpostazioni(),
    ) { entrate, settings ->
        val ciclo = calcolaCiclo(settings.paydayDay, LocalDate.now())
        EntrateUiState(
            cicloLabel = ciclo.formatRangeItaliano(),
            totaleLabel = Money(entrate.sumOf { it.importoCents }).formatEuro(),
            voci = entrate.map { it.toItem() },
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        EntrateUiState(
            cicloLabel = FinancialCycle.of(LocalDate.now(), 20).formatRangeItaliano(),
        ),
    )

    private fun Entrata.toItem(): EntrataListaItem =
        EntrataListaItem(
            id = id,
            importoLabel = Money(importoCents).formatEuro(),
            tipoLabel = tipo.toLabel(),
            dataLabel = dataAccredito.format(dateFmt),
            nota = nota,
        )
}

fun TipoEntrata.toLabel(): String = when (this) {
    TipoEntrata.STIPENDIO -> "Stipendio"
    TipoEntrata.EXTRA -> "Extra"
    TipoEntrata.ALTRO -> "Altro"
}
