package com.example.contabilidad.ui.inventory

import android.os.Bundle
import android.widget.EditText
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.example.contabilidad.R
import com.example.contabilidad.data.database.AppDatabase
import com.example.contabilidad.data.database.model.InventoryItem
import com.example.contabilidad.data.repository.AccountingRepositoryImpl
import kotlinx.coroutines.launch
import java.math.BigDecimal

class InventoryActivity : AppCompatActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val repository by lazy { AccountingRepositoryImpl(database) }
    private val viewModel: InventoryViewModel by viewModels {
        InventoryViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory)

        val adapter = InventoryAdapter(
            onBuyClicked = { item -> showBuyDialog(item) },
            onSellClicked = { item -> showSellDialog(item) }
        )
        val recyclerView: RecyclerView = findViewById(R.id.recycler_view_inventory)
        recyclerView.adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allItems.collect { items ->
                    adapter.submitList(items)
                }
            }
        }
    }

    private fun showBuyDialog(item: InventoryItem) {
        val quantityEditText = EditText(this)
        quantityEditText.hint = "Quantity"
        quantityEditText.inputType = android.text.InputType.TYPE_CLASS_NUMBER

        AlertDialog.Builder(this)
            .setTitle("Buy ${item.name}")
            .setView(quantityEditText)
            .setPositiveButton("Buy") { _, _ ->
                val quantity = quantityEditText.text.toString().toIntOrNull() ?: 0
                if (quantity > 0) {
                    // Assume payment from 'Cash' account (ID 2)
                    viewModel.purchaseItem(item.id, quantity, item.unitCost, 2L)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showSellDialog(item: InventoryItem) {
        val quantityEditText = EditText(this)
        quantityEditText.hint = "Quantity"
        quantityEditText.inputType = android.text.InputType.TYPE_CLASS_NUMBER

        val priceEditText = EditText(this)
        priceEditText.hint = "Sale Price per unit"
        priceEditText.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL

        val layout = android.widget.LinearLayout(this)
        layout.orientation = android.widget.LinearLayout.VERTICAL
        layout.addView(quantityEditText)
        layout.addView(priceEditText)

        AlertDialog.Builder(this)
            .setTitle("Sell ${item.name}")
            .setView(layout)
            .setPositiveButton("Sell") { _, _ ->
                val quantity = quantityEditText.text.toString().toIntOrNull() ?: 0
                val price = priceEditText.text.toString().toBigDecimalOrNull() ?: BigDecimal.ZERO
                if (quantity > 0 && price > BigDecimal.ZERO) {
                    // Hardcoded account IDs for simplicity
                    val cashAccountId = 2L
                    val salesRevenueAccountId = 4L
                    val cogsAccountId = 5L
                    viewModel.sellItem(item.id, quantity, price, cashAccountId, salesRevenueAccountId, cogsAccountId)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
