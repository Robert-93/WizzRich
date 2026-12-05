package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index("parentId"),
        Index(value = ["perUscite", "ordine"]),
    ],
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val parentId: Long? = null,
    val icona: String? = null,
    val coloreHex: String? = null,
    val perUscite: Boolean = true,
    val perEntrate: Boolean = false,
    val sistema: Boolean = false,
    val ordine: Int = 0,
)
