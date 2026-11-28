package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import it.wizzrich.finanze.core.database.enums.HoldingKind
import java.time.Instant

@Entity(
    tableName = "holdings",
    foreignKeys = [
        ForeignKey(
            entity = AssetEntity::class,
            parentColumns = ["id"],
            childColumns = ["assetId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("simbolo"), Index("assetId")],
)
data class HoldingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val assetId: Long? = null,
    val simbolo: String,
    val nome: String,
    val kind: HoldingKind,
    val quantitaMilli: Long,
    val prezzoCaricoCents: Long,
    val valoreAttualeCents: Long,
    val aggiornatoIl: Instant,
)
