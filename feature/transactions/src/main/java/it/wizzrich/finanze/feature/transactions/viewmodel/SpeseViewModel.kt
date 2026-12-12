package it.wizzrich.finanze.feature.transactions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.wizzrich.finanze.core.common.ciclo.FinancialCycle
import it.wizzrich.finanze.core.common.money.Money
import it.wizzrich.finanze.domain.model.Categoria
import it.wizzrich.finanze.domain.model.Movimento
import it.wizzrich.finanze.domain.repository.CategoryRepository
import it.wizzrich.finanze.domain.repository.SettingsRepository
import it.wizzrich.finanze.domain.usecase.CalcolaCicloFinanziario
import it.wizzrich.finanze.domain.usecase.OsservaSpeseNelCiclo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class SpesaListaItem(
    val id: Long,
    val importoLabel: String,
    val categoriaNome: String,
    val dataLabel: String,
    val nota: String?,
    val tipoSpesaLabel: String?,
)

data class SpeseUiState(
    val cicloLabel: String = "",
    val totaleSpesoLabel: String = Money.ZERO.formatEuro(),
    val voci: List<SpesaListaItem> = emptyList(),
    val caricamento: Boolean = true,
)

@HiltViewModel
class SpeseViewModel @Inject constructor(
    osservaSpese: OsservaSpeseNelCiclo,
    categoryRepository: CategoryRepository,
    settingsRepository: SettingsRepository,
    calcolaCiclo: CalcolaCicloFinanziario,
) : ViewModel() {

    private val dateFmt = DateTimeFormatter.ofPattern("d MMM", Locale.ITALIAN)

    val state: StateFlow<SpeseUiState> = combine(
        osservaSpese(),
        categoryRepository.osservaCategorie(),
        settingsRepository.osservaImpostazioni(),
    ) { spese, categorie, settings ->
        val ciclo = calcolaCiclo(settings.paydayDay, LocalDate.now())
        val byId = categorie.associateBy { it.id }
        SpeseUiState(
            cicloLabel = ciclo.formatRangeItaliano(),
            totaleSpesoLabel = Money(spese.sumOf { it.importoCents }).formatEuro(),
            voci = spese.map { it.toItem(byId) },
            caricamento = false,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        SpeseUiState(
            cicloLabel = FinancialCycle.of(LocalDate.now(), 20).formatRangeItaliano(),
        ),
    )

    private fun Movimento.toItem(categorie: Map<Long, Categoria>): SpesaListaItem =
        SpesaListaItem(
            id = id,
            importoLabel = Money(importoCents).formatEuro(),
            categoriaNome = categoryId?.let { categorie[it]?.nome } ?: "Senza categoria",
            dataLabel = data.format(dateFmt),
            nota = nota,
            tipoSpesaLabel = tipoSpesa?.name?.lowercase()?.replaceFirstChar { it.titlecase(Locale.ITALIAN) },
        )
}
