package it.wizzrich.finanze.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import it.wizzrich.finanze.core.database.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY ordine, nome")
    fun osservaTutte(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE sistema = 1")
    suspend fun getSistema(): List<CategoryEntity>

    @Query("SELECT COUNT(*) FROM categories WHERE sistema = 1")
    suspend fun countSistema(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long
}
