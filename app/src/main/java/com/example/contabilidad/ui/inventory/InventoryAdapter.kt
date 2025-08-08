package com.example.contabilidad.ui.inventory

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.contabilidad.R
import com.example.contabilidad.data.database.model.InventoryItem
import java.text.NumberFormat

import android.widget.Button

class InventoryAdapter(
    private val onBuyClicked: (InventoryItem) -> Unit,
    private val onSellClicked: (InventoryItem) -> Unit
) : ListAdapter<InventoryItem, InventoryAdapter.InventoryViewHolder>(InventoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InventoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.inventory_item, parent, false)
        return InventoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: InventoryViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item, onBuyClicked, onSellClicked)
    }

    class InventoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.item_name)
        private val costTextView: TextView = itemView.findViewById(R.id.item_cost)
        private val quantityTextView: TextView = itemView.findViewById(R.id.item_quantity)
        private val buyButton: Button = itemView.findViewById(R.id.button_buy)
        private val sellButton: Button = itemView.findViewById(R.id.button_sell)

        fun bind(
            item: InventoryItem,
            onBuyClicked: (InventoryItem) -> Unit,
            onSellClicked: (InventoryItem) -> Unit
        ) {
            nameTextView.text = item.name
            val format = NumberFormat.getCurrencyInstance()
            costTextView.text = "Cost: ${format.format(item.unitCost)}"
            quantityTextView.text = "Qty: ${item.quantity}"

            buyButton.setOnClickListener { onBuyClicked(item) }
            sellButton.setOnClickListener { onSellClicked(item) }
        }
    }
}

class InventoryDiffCallback : DiffUtil.ItemCallback<InventoryItem>() {
    override fun areItemsTheSame(oldItem: InventoryItem, newItem: InventoryItem): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: InventoryItem, newItem: InventoryItem): Boolean {
        return oldItem == newItem
    }
}
