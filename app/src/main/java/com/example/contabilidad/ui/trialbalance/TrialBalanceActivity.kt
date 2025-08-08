package com.example.contabilidad.ui.trialbalance

import android.os.Bundle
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

class TrialBalanceActivity : AppCompatActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val repository by lazy { AccountingRepositoryImpl(database) }
    private val viewModel: TrialBalanceViewModel by viewModels {
        TrialBalanceViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trial_balance)

        val adapter = TrialBalanceAdapter()
        val recyclerView: RecyclerView = findViewById(R.id.recycler_view_trial_balance)
        recyclerView.adapter = adapter

        observeViewModel(adapter)
    }

    private fun observeViewModel(adapter: TrialBalanceAdapter) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.submitList(state.items)

                    val format = NumberFormat.getCurrencyInstance()
                    findViewById<TextView>(R.id.total_debits).text = format.format(state.totalDebit)
                    findViewById<TextView>(R.id.total_credits).text = format.format(state.totalCredit)
                }
            }
        }
    }
}
