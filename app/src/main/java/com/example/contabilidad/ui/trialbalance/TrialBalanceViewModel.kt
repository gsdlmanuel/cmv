package com.example.contabilidad.ui.trialbalance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.contabilidad.data.database.model.Account
import com.example.contabilidad.data.database.model.AccountType
import com.example.contabilidad.data.repository.AccountingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.math.BigDecimal

data class TrialBalanceItem(
    val accountName: String,
    val debit: BigDecimal,
    val credit: BigDecimal
)

data class TrialBalanceUiState(
    val items: List<TrialBalanceItem> = emptyList(),
    val totalDebit: BigDecimal = BigDecimal.ZERO,
    val totalCredit: BigDecimal = BigDecimal.ZERO
)

class TrialBalanceViewModel(repository: AccountingRepository) : ViewModel() {

    val uiState: StateFlow<TrialBalanceUiState> = repository.getAllAccounts()
        .map { accounts ->
            var totalDebit = BigDecimal.ZERO
            var totalCredit = BigDecimal.ZERO

            val items = accounts.map { account ->
                val debit = if (account.balance > BigDecimal.ZERO && (account.type == AccountType.ASSET || account.type == AccountType.EXPENSE)) {
                    account.balance
                } else BigDecimal.ZERO

                val credit = if (account.balance > BigDecimal.ZERO && (account.type == AccountType.LIABILITY || account.type == AccountType.EQUITY || account.type == AccountType.REVENUE)) {
                    account.balance
                } else BigDecimal.ZERO

                totalDebit += debit
                totalCredit += credit

                TrialBalanceItem(account.name, debit, credit)
            }
            TrialBalanceUiState(items, totalDebit, totalCredit)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TrialBalanceUiState()
        )
}

class TrialBalanceViewModelFactory(private val repository: AccountingRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TrialBalanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TrialBalanceViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
