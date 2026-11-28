package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import it.wizzrich.finanze.core.database.enums.SavingGoalKind
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "saving_goals",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("completato"), Index("priorita"), Index("accountId")],
)
data class SavingGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val tipo: SavingGoalKind,
    val obiettivoCents: Long,
    val accumulatoCents: Long = 0,
    val dataObiettivo: LocalDate? = null,
    val priorita: Int = 1,
    val accountId: Long? = null,
    val completato: Boolean = false,
    val creatoIl: Instant,
    val aggiornatoIl: Instant,
)
