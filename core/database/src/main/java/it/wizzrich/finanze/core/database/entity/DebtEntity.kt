package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import it.wizzrich.finanze.core.database.enums.DebtStatus
import it.wizzrich.finanze.core.database.enums.DebtType
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "debts",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountAddebitoId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("stato"), Index("giornoAddebito"), Index("tipo"), Index("accountAddebitoId")],
)
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val tipo: DebtType,
    val banca: String? = null,
    val importoInizialeCents: Long,
    val residuoCents: Long,
    val tanBps: Int = 0,
    val taegBps: Int? = null,
    val rataCents: Long,
    val dataInizio: LocalDate,
    val dataFinePrevista: LocalDate? = null,
    val giornoAddebito: Int,
    val accountAddebitoId: Long? = null,
    val stato: DebtStatus = DebtStatus.ATTIVO,
    val note: String? = null,
    val creatoIl: Instant,
    val aggiornatoIl: Instant,
)
