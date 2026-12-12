package it.wizzrich.finanze.data.repository

import it.wizzrich.finanze.core.database.dao.TransactionDao
import it.wizzrich.finanze.core.database.enums.TransactionType
import it.wizzrich.finanze.data.mapper.toDomain
import it.wizzrich.finanze.data.mapper.toEntity
import it.wizzrich.finanze.domain.model.Movimento
import it.wizzrich.finanze.domain.model.TipoMovimento
import it.wizzrich.finanze.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
) : TransactionRepository {
    override fun osservaNelPeriodo(inizio: LocalDate, fine: LocalDate): Flow<List<Movimento>> =
        transactionDao.osservaNelPeriodo(inizio, fine).map { list -> list.map { it.toDomain() } }

    override fun osservaUsciteNelPeriodo(inizio: LocalDate, fine: LocalDate): Flow<List<Movimento>> =
        transactionDao.osservaPerTipoNelPeriodo(TransactionType.USCITA, inizio, fine)
            .map { list -> list.map { it.toDomain() } }

    override fun osservaSommaPerTipoNelPeriodo(
        tipo: TipoMovimento,
        inizio: LocalDate,
        fine: LocalDate,
    ): Flow<Long> =
        transactionDao.osservaSommaPerTipoNelPeriodo(
            TransactionType.valueOf(tipo.name),
            inizio,
            fine,
        )

    override suspend fun inserisci(movimento: Movimento): Long =
        transactionDao.insert(movimento.toEntity())

    override suspend fun elimina(id: Long) {
        transactionDao.deleteById(id)
    }
}
