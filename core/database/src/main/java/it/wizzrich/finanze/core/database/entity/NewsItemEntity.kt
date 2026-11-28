package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(
    tableName = "news_items",
    indices = [
        Index("pubblicatoIl"),
        Index("fonte"),
        Index(value = ["url"], unique = true),
    ],
)
data class NewsItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titolo: String,
    val sommario: String? = null,
    val url: String,
    val fonte: String,
    val pubblicatoIl: Instant,
    val salvatoIl: Instant,
    val interesseTag: String? = null,
)
