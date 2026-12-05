package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import it.wizzrich.finanze.core.database.enums.ExpenseKind
import it.wizzrich.finanze.core.database.enums.TransactionType
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = RecurringRuleEntity::class,
            parentColumns = ["id"],
            childColumns = ["recurringRuleId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index("data"),
        Index("accountId"),
        Index("categoryId"),
        Index(value = ["data", "tipo"]),
        Index("recurringRuleId"),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val categoryId: Long? = null,
    val tipo: TransactionType,
    val importoCents: Long,
    val data: LocalDate,
    val nota: String? = null,
    val expenseKind: ExpenseKind? = null,
    val recurringRuleId: Long? = null,
    val transferPeerId: Long? = null,
    val creatoIl: Instant,
    val aggiornatoIl: Instant,
)
