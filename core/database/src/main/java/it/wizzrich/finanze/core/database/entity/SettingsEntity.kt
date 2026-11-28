package it.wizzrich.finanze.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val paydayDay: Int = 20,
    val stipendioMedioCents: Long? = null,
    val valuta: String = "EUR",
    val onboardingCompletato: Boolean = false,
    val tema: String = "SISTEMA",
    val biometriaAbilitata: Boolean = false,
    val notificheMaxAlGiorno: Int = 2,
    val budgetMetodo: String = "50_30_20",
    val nomeUtente: String? = null,
)
