package it.wizzrich.finanze.domain.usecase

import it.wizzrich.finanze.domain.model.Movimento
import it.wizzrich.finanze.domain.repository.SettingsRepository
import it.wizzrich.finanze.domain.repository.TransactionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import java.time.LocalDate
import javax.inject.Inject

class OsservaSpeseNelCiclo @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val calcolaCiclo: CalcolaCicloFinanziario,
    private val transactionRepository: TransactionRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(riferimento: LocalDate = LocalDate.now()): Flow<List<Movimento>> {
        return settingsRepository.osservaImpostazioni().flatMapLatest { settings ->
            val ciclo = calcolaCiclo(settings.paydayDay, riferimento)
            transactionRepository.osservaUsciteNelPeriodo(ciclo.inizio, ciclo.fine)
        }
    }
}
