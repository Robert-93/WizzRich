package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import it.wizzrich.finanze.core.database.enums.ExpenseKind
import it.wizzrich.finanze.core.database.enums.RecurringFrequency
import it.wizzrich.finanze.core.database.enums.TransactionType
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "recurring_rules",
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
    ],
    indices = [Index("prossimaData"), Index("attiva"), Index("accountId"), Index("categoryId")],
)
data class RecurringRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val categoryId: Long? = null,
    val tipo: TransactionType,
    val importoCents: Long,
    val frequenza: RecurringFrequency,
    val giornoDelMese: Int? = null,
    val giornoSettimana: Int? = null,
    val prossimaData: LocalDate,
    val fineIl: LocalDate? = null,
    val nota: String? = null,
    val expenseKind: ExpenseKind? = null,
    val attiva: Boolean = true,
    val promemoriaGiorniPrima: Int = 3,
    val creatoIl: Instant,
    val aggiornatoIl: Instant,
)
