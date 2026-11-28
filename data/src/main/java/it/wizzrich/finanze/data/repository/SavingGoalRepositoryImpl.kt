package it.wizzrich.finanze.data.repository

import it.wizzrich.finanze.core.database.dao.SavingGoalDao
import it.wizzrich.finanze.data.mapper.toDomain
import it.wizzrich.finanze.data.mapper.toEntity
import it.wizzrich.finanze.domain.model.ObiettivoRisparmio
import it.wizzrich.finanze.domain.repository.SavingGoalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavingGoalRepositoryImpl @Inject constructor(
    private val savingGoalDao: SavingGoalDao,
) : SavingGoalRepository {
    override fun osservaObiettivi(): Flow<List<ObiettivoRisparmio>> =
        savingGoalDao.osservaTutti().map { list -> list.map { it.toDomain() } }

    override suspend fun inserisci(obiettivo: ObiettivoRisparmio): Long =
        savingGoalDao.insert(obiettivo.toEntity())
}
