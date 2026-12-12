package it.wizzrich.finanze.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import it.wizzrich.finanze.core.database.entity.TransactionEntity
import it.wizzrich.finanze.core.database.enums.TransactionType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface TransactionDao {
    @Query(
        """
        SELECT * FROM transactions
        WHERE data >= :inizio AND data <= :fine
        ORDER BY data DESC, id DESC
        """,
    )
    fun osservaNelPeriodo(inizio: LocalDate, fine: LocalDate): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE tipo = :tipo AND data >= :inizio AND data <= :fine
        ORDER BY data DESC, id DESC
        """,
    )
    fun osservaPerTipoNelPeriodo(
        tipo: TransactionType,
        inizio: LocalDate,
        fine: LocalDate,
    ): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT COALESCE(SUM(importoCents), 0) FROM transactions
        WHERE tipo = :tipo AND data >= :inizio AND data <= :fine
        """,
    )
    fun osservaSommaPerTipoNelPeriodo(
        tipo: TransactionType,
        inizio: LocalDate,
        fine: LocalDate,
    ): Flow<Long>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)
}
