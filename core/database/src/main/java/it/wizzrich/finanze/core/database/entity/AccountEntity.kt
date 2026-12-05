package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import it.wizzrich.finanze.core.database.enums.AccountType
import java.time.Instant

@Entity(
    tableName = "accounts",
    indices = [Index("tipo"), Index("archiviato")],
)
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val tipo: AccountType,
    val saldoInizialeCents: Long = 0,
    val coloreHex: String? = null,
    val icona: String? = null,
    val inclusoInNetWorth: Boolean = true,
    val archiviato: Boolean = false,
    val creatoIl: Instant,
    val aggiornatoIl: Instant,
)
