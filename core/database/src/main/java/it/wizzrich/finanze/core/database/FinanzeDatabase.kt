package it.wizzrich.finanze.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import it.wizzrich.finanze.core.database.converter.Converters
import it.wizzrich.finanze.core.database.dao.AccountDao
import it.wizzrich.finanze.core.database.dao.BudgetDao
import it.wizzrich.finanze.core.database.dao.CategoryDao
import it.wizzrich.finanze.core.database.dao.DebtDao
import it.wizzrich.finanze.core.database.dao.IncomeDao
import it.wizzrich.finanze.core.database.dao.SavingGoalDao
import it.wizzrich.finanze.core.database.dao.SettingsDao
import it.wizzrich.finanze.core.database.dao.TransactionDao
import it.wizzrich.finanze.core.database.entity.AccountEntity
import it.wizzrich.finanze.core.database.entity.AssetEntity
import it.wizzrich.finanze.core.database.entity.BudgetEntity
import it.wizzrich.finanze.core.database.entity.CategoryEntity
import it.wizzrich.finanze.core.database.entity.CoachMessageEntity
import it.wizzrich.finanze.core.database.entity.DebtEntity
import it.wizzrich.finanze.core.database.entity.DebtPaymentEntity
import it.wizzrich.finanze.core.database.entity.HoldingEntity
import it.wizzrich.finanze.core.database.entity.IncomeEntity
import it.wizzrich.finanze.core.database.entity.NewsItemEntity
import it.wizzrich.finanze.core.database.entity.RecurringRuleEntity
import it.wizzrich.finanze.core.database.entity.SavingGoalEntity
import it.wizzrich.finanze.core.database.entity.SettingsEntity
import it.wizzrich.finanze.core.database.entity.TransactionEntity
import it.wizzrich.finanze.core.database.security.DatabaseOpenHelperFactoryProvider
import it.wizzrich.finanze.core.database.security.PlaintextDatabaseOpenHelperFactoryProvider
import it.wizzrich.finanze.core.database.seed.CategorySeed
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        RecurringRuleEntity::class,
        BudgetEntity::class,
        IncomeEntity::class,
        DebtEntity::class,
        DebtPaymentEntity::class,
        SavingGoalEntity::class,
        AssetEntity::class,
        HoldingEntity::class,
        NewsItemEntity::class,
        CoachMessageEntity::class,
        SettingsEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class FinanzeDatabase : RoomDatabase() {
    abstract fun settingsDao(): SettingsDao
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun debtDao(): DebtDao
    abstract fun savingGoalDao(): SavingGoalDao
    abstract fun transactionDao(): TransactionDao
    abstract fun incomeDao(): IncomeDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        const val NOME_DB = "finanze.db"

        fun build(
            context: Context,
            factoryProvider: DatabaseOpenHelperFactoryProvider = PlaintextDatabaseOpenHelperFactoryProvider(),
        ): FinanzeDatabase {
            val builder = Room.databaseBuilder(
                context.applicationContext,
                FinanzeDatabase::class.java,
                NOME_DB,
            )
            factoryProvider.create()?.let { builder.openHelperFactory(it) }
            return builder
                .addCallback(SeedCallback())
                .fallbackToDestructiveMigration()
                .build()
        }
    }

    private class SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Seed sincronizzato via SQL grezzo non tipizzato: inserimento post-apertura
            // gestito da DatabaseSeeder dopo che Room è pronto.
        }
    }
}

/**
 * Popola categorie sistema e settings di default se assenti.
 */
class DatabaseSeeder(private val database: FinanzeDatabase) {
    fun seedIfNeeded(scope: CoroutineScope = CoroutineScope(Dispatchers.IO)) {
        scope.launch {
            val categoryDao = database.categoryDao()
            if (categoryDao.countSistema() == 0) {
                categoryDao.insertAll(CategorySeed.categorieSistema())
            }
            val settingsDao = database.settingsDao()
            if (settingsDao.get() == null) {
                settingsDao.upsert(SettingsEntity())
            }
        }
    }
}
