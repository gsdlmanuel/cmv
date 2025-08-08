package com.example.contabilidad.ui.accountdetail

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

class AccountDetailActivity : AppCompatActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val repository by lazy { AccountingRepositoryImpl(database) }
    private val viewModel: AccountDetailViewModel by viewModels {
        AccountDetailViewModelFactory(repository, this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account_detail)

        val adapter = LedgerEntryAdapter()
        val recyclerView: RecyclerView = findViewById(R.id.recycler_view_account_entries)
        recyclerView.adapter = adapter

        observeViewModel(adapter)
    }

    private fun observeViewModel(adapter: LedgerEntryAdapter) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.account.collect { account ->
                        account?.let {
                            findViewById<TextView>(R.id.detail_account_name).text = it.name
                            val format = NumberFormat.getCurrencyInstance()
                            findViewById<TextView>(R.id.detail_account_balance).text = "Balance: ${format.format(it.balance)}"
                        }
                    }
                }
                launch {
                    viewModel.entries.collect { entries ->
                        adapter.submitList(entries)
                    }
                }
            }
        }
    }
}
