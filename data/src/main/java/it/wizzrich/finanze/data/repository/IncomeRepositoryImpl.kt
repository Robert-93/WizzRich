package it.wizzrich.finanze.data.repository

import it.wizzrich.finanze.core.database.dao.IncomeDao
import it.wizzrich.finanze.data.mapper.toDomain
import it.wizzrich.finanze.data.mapper.toEntity
import it.wizzrich.finanze.domain.model.Entrata
import it.wizzrich.finanze.domain.repository.IncomeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IncomeRepositoryImpl @Inject constructor(
    private val incomeDao: IncomeDao,
) : IncomeRepository {
    override fun osservaNelPeriodo(inizio: LocalDate, fine: LocalDate): Flow<List<Entrata>> =
        incomeDao.osservaNelPeriodo(inizio, fine).map { list -> list.map { it.toDomain() } }

    override fun osservaSommaNelPeriodo(inizio: LocalDate, fine: LocalDate): Flow<Long> =
        incomeDao.osservaSommaNelPeriodo(inizio, fine)

    override suspend fun inserisci(entrata: Entrata): Long =
        incomeDao.insert(entrata.toEntity())

    override suspend fun elimina(id: Long) {
        incomeDao.deleteById(id)
    }
}
