package com.example.contabilidad.ui.transactions

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.example.contabilidad.R
import com.example.contabilidad.data.database.AppDatabase
import com.example.contabilidad.data.repository.AccountingRepositoryImpl
import kotlinx.coroutines.launch
import java.text.NumberFormat

class TransactionActivity : AppCompatActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val repository by lazy { AccountingRepositoryImpl(database) }
    private val viewModel: TransactionViewModel by viewModels {
        TransactionViewModelFactory(repository)
    }

    private lateinit var adapter: TransactionEntryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaction)

        adapter = TransactionEntryAdapter { index, entry ->
            viewModel.updateEntry(index, entry)
        }

        val recyclerView: RecyclerView = findViewById(R.id.recycler_view_entries)
        recyclerView.adapter = adapter

        val saveButton: Button = findViewById(R.id.button_save_transaction)
        saveButton.setOnClickListener {
            viewModel.saveTransaction()
            finish() // Close activity after saving
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Observe UI state for entries and totals
                launch {
                    viewModel.uiState.collect { state ->
                        adapter.submitList(state.entries)

                        val format = NumberFormat.getCurrencyInstance()
                        findViewById<TextView>(R.id.total_debits).text = format.format(state.totalDebit)
                        findViewById<TextView>(R.id.total_credits).text = format.format(state.totalCredit)

                        findViewById<Button>(R.id.button_save_transaction).isEnabled = state.isBalanced
                    }
                }

                // Observe the list of all accounts for the spinners
                launch {
                    viewModel.allAccounts.collect { accounts ->
                        adapter.setAccounts(accounts)
                    }
                }
            }
        }
    }
}
