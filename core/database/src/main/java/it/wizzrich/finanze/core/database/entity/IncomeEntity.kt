package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import it.wizzrich.finanze.core.database.enums.IncomeType
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "incomes",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index("cicloInizio"),
        Index("tipo"),
        Index("dataAccredito"),
        Index("accountId"),
        Index("transactionId"),
    ],
)
data class IncomeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val tipo: IncomeType,
    val importoCents: Long,
    val dataAccredito: LocalDate,
    val cicloInizio: LocalDate,
    val nota: String? = null,
    val transactionId: Long? = null,
    val creatoIl: Instant,
    val aggiornatoIl: Instant,
)
