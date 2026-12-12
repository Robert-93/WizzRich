package it.wizzrich.finanze.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import it.wizzrich.finanze.core.database.entity.IncomeEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface IncomeDao {
    @Query(
        """
        SELECT * FROM incomes
        WHERE cicloInizio = :cicloInizio
        ORDER BY dataAccredito DESC, id DESC
        """,
    )
    fun osservaPerCiclo(cicloInizio: LocalDate): Flow<List<IncomeEntity>>

    @Query(
        """
        SELECT * FROM incomes
        WHERE dataAccredito >= :inizio AND dataAccredito <= :fine
        ORDER BY dataAccredito DESC, id DESC
        """,
    )
    fun osservaNelPeriodo(inizio: LocalDate, fine: LocalDate): Flow<List<IncomeEntity>>

    @Query(
        """
        SELECT COALESCE(SUM(importoCents), 0) FROM incomes
        WHERE dataAccredito >= :inizio AND dataAccredito <= :fine
        """,
    )
    fun osservaSommaNelPeriodo(inizio: LocalDate, fine: LocalDate): Flow<Long>

    @Query("SELECT * FROM incomes WHERE id = :id")
    suspend fun getById(id: Long): IncomeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(income: IncomeEntity): Long

    @Update
    suspend fun update(income: IncomeEntity)

    @Query("DELETE FROM incomes WHERE id = :id")
    suspend fun deleteById(id: Long)
}
