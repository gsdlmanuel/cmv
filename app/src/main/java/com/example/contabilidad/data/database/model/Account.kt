package com.example.contabilidad.data.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal

enum class AccountType {
    ASSET,       // Activo
    LIABILITY,   // Pasivo
    EQUITY,      // Patrimonio
    REVENUE,     // Ingresos
    EXPENSE      // Gastos
}

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: AccountType,
    val balance: BigDecimal
)
