package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import it.wizzrich.finanze.core.database.enums.CoachRole
import java.time.Instant

@Entity(
    tableName = "coach_messages",
    indices = [Index(value = ["sessioneId", "creatoIl"])],
)
data class CoachMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ruolo: CoachRole,
    val contenuto: String,
    val creatoIl: Instant,
    val numeriJson: String? = null,
    val sessioneId: String,
)
