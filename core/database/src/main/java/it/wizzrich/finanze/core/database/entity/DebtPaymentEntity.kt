package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "debt_payments",
    foreignKeys = [
        ForeignKey(
            entity = DebtEntity::class,
            parentColumns = ["id"],
            childColumns = ["debtId"],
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
        Index(value = ["debtId", "dataScadenza"]),
        Index("dataPagamento"),
        Index("transactionId"),
    ],
)
data class DebtPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val debtId: Long,
    val dataScadenza: LocalDate,
    val dataPagamento: LocalDate? = null,
    val quotaCapitaleCents: Long,
    val quotaInteressiCents: Long,
    val totaleCents: Long,
    val transactionId: Long? = null,
    val numeroRata: Int,
)
