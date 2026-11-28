package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import it.wizzrich.finanze.core.database.enums.BudgetPeriod
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "budgets",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["categoryId", "cicloInizio"], unique = true),
        Index("cicloInizio"),
    ],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long? = null,
    val cicloInizio: LocalDate,
    val cicloFine: LocalDate,
    val limiteCents: Long,
    val periodo: BudgetPeriod = BudgetPeriod.CICLO_FINANZIARIO,
    val creatoIl: Instant,
    val aggiornatoIl: Instant,
)
