package com.example.contabilidad.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.contabilidad.data.database.model.Account
import com.example.contabilidad.data.database.model.AccountType
import com.example.contabilidad.data.database.model.JournalEntry
import com.example.contabilidad.data.repository.AccountingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.Date

data class TransactionUiState(
    val description: String = "",
    val date: Date = Date(),
    val entries: List<JournalEntry> = listOf(
        // Start with two empty entries for convenience
        JournalEntry(debit = BigDecimal.ZERO, credit = BigDecimal.ZERO, accountId = 0, transactionId = 0),
        JournalEntry(debit = BigDecimal.ZERO, credit = BigDecimal.ZERO, accountId = 0, transactionId = 0)
    ),
    val totalDebit: BigDecimal = BigDecimal.ZERO,
    val totalCredit: BigDecimal = BigDecimal.ZERO,
    val isBalanced: Boolean = false
)

class TransactionViewModel(private val repository: AccountingRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()

    val allAccounts: StateFlow<List<Account>> = repository.getAllAccounts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addEntry() {
        _uiState.update { currentState ->
            val newEntries = currentState.entries + JournalEntry(debit = BigDecimal.ZERO, credit = BigDecimal.ZERO, accountId = 0, transactionId = 0)
            currentState.copy(entries = newEntries)
        }
    }

    fun updateEntry(index: Int, updatedEntry: JournalEntry) {
        _uiState.update { currentState ->
            val newEntries = currentState.entries.toMutableList()
            newEntries[index] = updatedEntry
            val totalDebit = newEntries.fold(BigDecimal.ZERO) { acc, entry -> acc + entry.debit }
            val totalCredit = newEntries.fold(BigDecimal.ZERO) { acc, entry -> acc + entry.credit }
            currentState.copy(
                entries = newEntries,
                totalDebit = totalDebit,
                totalCredit = totalCredit,
                isBalanced = totalDebit == totalCredit && totalDebit > BigDecimal.ZERO
            )
        }
    }

    fun saveTransaction() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.isBalanced) {
                repository.postTransaction(state.description, state.entries, state.date)
            }
        }
    }
}

class TransactionViewModelFactory(private val repository: AccountingRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransactionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TransactionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
