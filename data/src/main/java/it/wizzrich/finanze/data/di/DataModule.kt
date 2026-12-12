package it.wizzrich.finanze.data.di

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import it.wizzrich.finanze.core.database.DatabaseSeeder
import it.wizzrich.finanze.core.database.FinanzeDatabase
import it.wizzrich.finanze.core.database.dao.AccountDao
import it.wizzrich.finanze.core.database.dao.BudgetDao
import it.wizzrich.finanze.core.database.dao.CategoryDao
import it.wizzrich.finanze.core.database.dao.DebtDao
import it.wizzrich.finanze.core.database.dao.IncomeDao
import it.wizzrich.finanze.core.database.dao.SavingGoalDao
import it.wizzrich.finanze.core.database.dao.SettingsDao
import it.wizzrich.finanze.core.database.dao.TransactionDao
import it.wizzrich.finanze.core.database.security.DatabaseOpenHelperFactoryProvider
import it.wizzrich.finanze.core.database.security.PlaintextDatabaseOpenHelperFactoryProvider
import it.wizzrich.finanze.data.repository.AccountRepositoryImpl
import it.wizzrich.finanze.data.repository.BudgetRepositoryImpl
import it.wizzrich.finanze.data.repository.CategoryRepositoryImpl
import it.wizzrich.finanze.data.repository.DebtRepositoryImpl
import it.wizzrich.finanze.data.repository.IncomeRepositoryImpl
import it.wizzrich.finanze.data.repository.OnboardingRepositoryImpl
import it.wizzrich.finanze.data.repository.SavingGoalRepositoryImpl
import it.wizzrich.finanze.data.repository.SettingsRepositoryImpl
import it.wizzrich.finanze.data.repository.TransactionRepositoryImpl
import it.wizzrich.finanze.domain.repository.AccountRepository
import it.wizzrich.finanze.domain.repository.BudgetRepository
import it.wizzrich.finanze.domain.repository.CategoryRepository
import it.wizzrich.finanze.domain.repository.DebtRepository
import it.wizzrich.finanze.domain.repository.IncomeRepository
import it.wizzrich.finanze.domain.repository.OnboardingRepository
import it.wizzrich.finanze.domain.repository.SavingGoalRepository
import it.wizzrich.finanze.domain.repository.SettingsRepository
import it.wizzrich.finanze.domain.repository.TransactionRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideOpenHelperFactoryProvider(): DatabaseOpenHelperFactoryProvider =
        PlaintextDatabaseOpenHelperFactoryProvider()

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        factoryProvider: DatabaseOpenHelperFactoryProvider,
    ): FinanzeDatabase {
        val db = FinanzeDatabase.build(context, factoryProvider)
        DatabaseSeeder(db).seedIfNeeded()
        return db
    }

    @Provides fun provideSettingsDao(db: FinanzeDatabase): SettingsDao = db.settingsDao()
    @Provides fun provideAccountDao(db: FinanzeDatabase): AccountDao = db.accountDao()
    @Provides fun provideCategoryDao(db: FinanzeDatabase): CategoryDao = db.categoryDao()
    @Provides fun provideDebtDao(db: FinanzeDatabase): DebtDao = db.debtDao()
    @Provides fun provideSavingGoalDao(db: FinanzeDatabase): SavingGoalDao = db.savingGoalDao()
    @Provides fun provideTransactionDao(db: FinanzeDatabase): TransactionDao = db.transactionDao()
    @Provides fun provideIncomeDao(db: FinanzeDatabase): IncomeDao = db.incomeDao()
    @Provides fun provideBudgetDao(db: FinanzeDatabase): BudgetDao = db.budgetDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton
    abstract fun bindSettings(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds @Singleton
    abstract fun bindAccount(impl: AccountRepositoryImpl): AccountRepository

    @Binds @Singleton
    abstract fun bindCategory(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds @Singleton
    abstract fun bindDebt(impl: DebtRepositoryImpl): DebtRepository

    @Binds @Singleton
    abstract fun bindSavingGoal(impl: SavingGoalRepositoryImpl): SavingGoalRepository

    @Binds @Singleton
    abstract fun bindOnboarding(impl: OnboardingRepositoryImpl): OnboardingRepository

    @Binds @Singleton
    abstract fun bindTransaction(impl: TransactionRepositoryImpl): TransactionRepository

    @Binds @Singleton
    abstract fun bindIncome(impl: IncomeRepositoryImpl): IncomeRepository

    @Binds @Singleton
    abstract fun bindBudget(impl: BudgetRepositoryImpl): BudgetRepository
}
