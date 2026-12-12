package it.wizzrich.finanze.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import it.wizzrich.finanze.core.database.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface BudgetDao {
    @Query(
        """
        SELECT * FROM budgets
        WHERE cicloInizio = :cicloInizio
        ORDER BY categoryId
        """,
    )
    fun osservaNelCiclo(cicloInizio: LocalDate): Flow<List<BudgetEntity>>

    @Query(
        """
        SELECT * FROM budgets
        WHERE categoryId = :categoryId AND cicloInizio = :cicloInizio
        LIMIT 1
        """,
    )
    suspend fun getPerCategoriaNelCiclo(categoryId: Long, cicloInizio: LocalDate): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity): Long

    @Update
    suspend fun update(budget: BudgetEntity)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteById(id: Long)
}
