package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.domain.model.Entrata
import it.wizzrich.finanze.domain.repository.IncomeRepository
import it.wizzrich.finanze.domain.repository.SettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import java.time.LocalDate
import javax.inject.Inject

class OsservaEntrateNelCiclo @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val calcolaCiclo: CalcolaCicloFinanziario,
    private val incomeRepository: IncomeRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(riferimento: LocalDate = LocalDate.now()): Flow<List<Entrata>> {
        return settingsRepository.osservaImpostazioni().flatMapLatest { settings ->
            val ciclo = calcolaCiclo(settings.paydayDay, riferimento)
            incomeRepository.osservaNelPeriodo(ciclo.inizio, ciclo.fine)
        }
    }
}
