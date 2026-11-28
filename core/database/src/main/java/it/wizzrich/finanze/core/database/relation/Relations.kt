package it.wizzrich.finanze.core.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import it.wizzrich.finanze.core.database.entity.AccountEntity
import it.wizzrich.finanze.core.database.entity.AssetEntity
import it.wizzrich.finanze.core.database.entity.CategoryEntity
import it.wizzrich.finanze.core.database.entity.DebtEntity
import it.wizzrich.finanze.core.database.entity.DebtPaymentEntity
import it.wizzrich.finanze.core.database.entity.HoldingEntity
import it.wizzrich.finanze.core.database.entity.SavingGoalEntity
import it.wizzrich.finanze.core.database.entity.TransactionEntity

data class AccountWithTransactions(
    @Embedded val account: AccountEntity,
    @Relation(parentColumn = "id", entityColumn = "accountId")
    val transactions: List<TransactionEntity>,
)

data class CategoryWithChildren(
    @Embedded val category: CategoryEntity,
    @Relation(parentColumn = "id", entityColumn = "parentId")
    val children: List<CategoryEntity>,
)

data class DebtWithPayments(
    @Embedded val debt: DebtEntity,
    @Relation(parentColumn = "id", entityColumn = "debtId")
    val payments: List<DebtPaymentEntity>,
)

data class SavingGoalWithAccount(
    @Embedded val goal: SavingGoalEntity,
    @Relation(parentColumn = "accountId", entityColumn = "id")
    val account: AccountEntity?,
)

data class AssetWithHoldings(
    @Embedded val asset: AssetEntity,
    @Relation(parentColumn = "id", entityColumn = "assetId")
    val holdings: List<HoldingEntity>,
)

data class TransactionWithCategoryAndAccount(
    @Embedded val transaction: TransactionEntity,
    @Relation(parentColumn = "categoryId", entityColumn = "id")
    val category: CategoryEntity?,
    @Relation(parentColumn = "accountId", entityColumn = "id")
    val account: AccountEntity?,
)
