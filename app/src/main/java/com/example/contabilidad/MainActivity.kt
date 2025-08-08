package com.example.contabilidad

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.example.contabilidad.data.database.AppDatabase
import com.example.contabilidad.data.repository.AccountingRepositoryImpl
import com.example.contabilidad.ui.accountdetail.AccountDetailActivity
import com.example.contabilidad.ui.accounts.AccountAdapter
import com.example.contabilidad.ui.accounts.AccountsViewModel
import com.example.contabilidad.ui.accounts.AccountsViewModelFactory
import com.example.contabilidad.ui.inventory.InventoryActivity
import com.example.contabilidad.ui.transactions.TransactionActivity
import com.example.contabilidad.ui.trialbalance.TrialBalanceActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val repository by lazy { AccountingRepositoryImpl(database) }
    private val viewModel: AccountsViewModel by viewModels {
        AccountsViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val adapter = AccountAdapter { account ->
            val intent = Intent(this, AccountDetailActivity::class.java).apply {
                putExtra("accountId", account.id)
            }
            startActivity(intent)
        }
        val recyclerView: RecyclerView = findViewById(R.id.recycler_view_accounts)
        recyclerView.adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allAccounts.collect { accounts ->
                    adapter.submitList(accounts)
                }
            }
        }

        val fab: FloatingActionButton = findViewById(R.id.fab_add_account)
        fab.setOnClickListener {
            val intent = Intent(this, TransactionActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_trial_balance -> {
                val intent = Intent(this, TrialBalanceActivity::class.java)
                startActivity(intent)
                true
            }
            R.id.action_inventory -> {
                val intent = Intent(this, InventoryActivity::class.java)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
