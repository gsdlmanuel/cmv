package com.example.contabilidad.ui.trialbalance

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.contabilidad.R
import java.math.BigDecimal
import java.text.NumberFormat

class TrialBalanceAdapter : ListAdapter<TrialBalanceItem, TrialBalanceAdapter.TrialBalanceViewHolder>(TrialBalanceDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrialBalanceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.trial_balance_item, parent, false)
        return TrialBalanceViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrialBalanceViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    class TrialBalanceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.item_account_name)
        private val debitTextView: TextView = itemView.findViewById(R.id.item_debit)
        private val creditTextView: TextView = itemView.findViewById(R.id.item_credit)

        fun bind(item: TrialBalanceItem) {
            nameTextView.text = item.accountName
            val format = NumberFormat.getCurrencyInstance()

            debitTextView.text = if (item.debit > BigDecimal.ZERO) format.format(item.debit) else ""
            creditTextView.text = if (item.credit > BigDecimal.ZERO) format.format(item.credit) else ""
        }
    }
}

class TrialBalanceDiffCallback : DiffUtil.ItemCallback<TrialBalanceItem>() {
    override fun areItemsTheSame(oldItem: TrialBalanceItem, newItem: TrialBalanceItem): Boolean {
        return oldItem.accountName == newItem.accountName
    }

    override fun areContentsTheSame(oldItem: TrialBalanceItem, newItem: TrialBalanceItem): Boolean {
        return oldItem == newItem
    }
}
