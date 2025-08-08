package com.example.contabilidad.ui.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.contabilidad.data.database.model.InventoryItem
import com.example.contabilidad.data.repository.AccountingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal

class InventoryViewModel(private val repository: AccountingRepository) : ViewModel() {

    val allItems: StateFlow<List<InventoryItem>> = repository.getAllInventoryItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addItem(name: String, description: String, quantity: Int, unitCost: BigDecimal) {
        viewModelScope.launch {
            repository.addInventoryItem(name, description, quantity, unitCost)
        }
    }

    fun purchaseItem(itemId: Long, quantity: Int, unitCost: BigDecimal, paymentAccountId: Long) {
        viewModelScope.launch {
            repository.purchaseInventory(itemId, quantity, unitCost, paymentAccountId)
        }
    }

    fun sellItem(itemId: Long, quantity: Int, salePrice: BigDecimal, cashAccountId: Long, salesRevenueAccountId: Long, cogsAccountId: Long) {
        viewModelScope.launch {
            // Assuming cash sale for simplicity, so accountsReceivableAccountId is not used here.
            repository.sellInventory(itemId, quantity, salePrice, cashAccountId, 0L, salesRevenueAccountId, cogsAccountId)
        }
    }
}

class InventoryViewModelFactory(private val repository: AccountingRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InventoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return InventoryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
