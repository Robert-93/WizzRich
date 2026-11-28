package it.wizzrich.finanze.data.repository

import it.wizzrich.finanze.core.database.dao.DebtDao
import it.wizzrich.finanze.data.mapper.toDomain
import it.wizzrich.finanze.data.mapper.toEntity
import it.wizzrich.finanze.domain.model.Debito
import it.wizzrich.finanze.domain.repository.DebtRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DebtRepositoryImpl @Inject constructor(
    private val debtDao: DebtDao,
) : DebtRepository {
    override fun osservaDebiti(): Flow<List<Debito>> =
        debtDao.osservaTutti().map { list -> list.map { it.toDomain() } }

    override suspend fun inserisci(debito: Debito): Long =
        debtDao.insert(debito.toEntity())

    override suspend fun inserisciTutti(debiti: List<Debito>): List<Long> =
        debtDao.insertAll(debiti.map { it.toEntity() })
}
