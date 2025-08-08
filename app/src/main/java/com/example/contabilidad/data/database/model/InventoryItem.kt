package com.example.contabilidad.data.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal

@Entity(tableName = "inventory_items")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val quantity: Int,
    val unitCost: BigDecimal,
    val sku: String? = null // Stock Keeping Unit
)
