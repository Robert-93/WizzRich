package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import it.wizzrich.finanze.core.database.enums.AssetType
import java.time.Instant

@Entity(
    tableName = "assets",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("tipo"), Index("inclusoInNetWorth"), Index("accountId")],
)
data class AssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val tipo: AssetType,
    val valoreCents: Long,
    val accountId: Long? = null,
    val inclusoInNetWorth: Boolean = true,
    val aggiornatoIl: Instant,
    val note: String? = null,
)
