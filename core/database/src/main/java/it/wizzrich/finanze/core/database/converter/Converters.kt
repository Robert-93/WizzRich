package it.wizzrich.finanze.core.database.converter

import androidx.room.TypeConverter
import it.wizzrich.finanze.core.database.enums.AccountType
import it.wizzrich.finanze.core.database.enums.AssetType
import it.wizzrich.finanze.core.database.enums.BudgetPeriod
import it.wizzrich.finanze.core.database.enums.CoachRole
import it.wizzrich.finanze.core.database.enums.DebtStatus
import it.wizzrich.finanze.core.database.enums.DebtType
import it.wizzrich.finanze.core.database.enums.ExpenseKind
import it.wizzrich.finanze.core.database.enums.HoldingKind
import it.wizzrich.finanze.core.database.enums.IncomeType
import it.wizzrich.finanze.core.database.enums.RecurringFrequency
import it.wizzrich.finanze.core.database.enums.SavingGoalKind
import it.wizzrich.finanze.core.database.enums.TransactionType
import java.time.Instant
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? = value?.let { LocalDate.ofEpochDay(it) }

    @TypeConverter
    fun localDateToEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun fromEpochMilli(value: Long?): Instant? = value?.let { Instant.ofEpochMilli(it) }

    @TypeConverter
    fun instantToEpochMilli(instant: Instant?): Long? = instant?.toEpochMilli()

    @TypeConverter fun accountTypeToString(v: AccountType?): String? = v?.name
    @TypeConverter fun stringToAccountType(v: String?): AccountType? = v?.let { AccountType.valueOf(it) }

    @TypeConverter fun transactionTypeToString(v: TransactionType?): String? = v?.name
    @TypeConverter fun stringToTransactionType(v: String?): TransactionType? = v?.let { TransactionType.valueOf(it) }

    @TypeConverter fun expenseKindToString(v: ExpenseKind?): String? = v?.name
    @TypeConverter fun stringToExpenseKind(v: String?): ExpenseKind? = v?.let { ExpenseKind.valueOf(it) }

    @TypeConverter fun recurringFrequencyToString(v: RecurringFrequency?): String? = v?.name
    @TypeConverter fun stringToRecurringFrequency(v: String?): RecurringFrequency? =
        v?.let { RecurringFrequency.valueOf(it) }

    @TypeConverter fun budgetPeriodToString(v: BudgetPeriod?): String? = v?.name
    @TypeConverter fun stringToBudgetPeriod(v: String?): BudgetPeriod? = v?.let { BudgetPeriod.valueOf(it) }

    @TypeConverter fun incomeTypeToString(v: IncomeType?): String? = v?.name
    @TypeConverter fun stringToIncomeType(v: String?): IncomeType? = v?.let { IncomeType.valueOf(it) }

    @TypeConverter fun debtTypeToString(v: DebtType?): String? = v?.name
    @TypeConverter fun stringToDebtType(v: String?): DebtType? = v?.let { DebtType.valueOf(it) }

    @TypeConverter fun debtStatusToString(v: DebtStatus?): String? = v?.name
    @TypeConverter fun stringToDebtStatus(v: String?): DebtStatus? = v?.let { DebtStatus.valueOf(it) }

    @TypeConverter fun assetTypeToString(v: AssetType?): String? = v?.name
    @TypeConverter fun stringToAssetType(v: String?): AssetType? = v?.let { AssetType.valueOf(it) }

    @TypeConverter fun holdingKindToString(v: HoldingKind?): String? = v?.name
    @TypeConverter fun stringToHoldingKind(v: String?): HoldingKind? = v?.let { HoldingKind.valueOf(it) }

    @TypeConverter fun savingGoalKindToString(v: SavingGoalKind?): String? = v?.name
    @TypeConverter fun stringToSavingGoalKind(v: String?): SavingGoalKind? =
        v?.let { SavingGoalKind.valueOf(it) }

    @TypeConverter fun coachRoleToString(v: CoachRole?): String? = v?.name
    @TypeConverter fun stringToCoachRole(v: String?): CoachRole? = v?.let { CoachRole.valueOf(it) }
}
