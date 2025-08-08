package com.example.contabilidad.ui.accountdetail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.contabilidad.R
import com.example.contabilidad.data.database.model.JournalEntry
import java.math.BigDecimal
import java.text.NumberFormat

class LedgerEntryAdapter : ListAdapter<JournalEntry, LedgerEntryAdapter.LedgerEntryViewHolder>(LedgerEntryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LedgerEntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.ledger_entry_item, parent, false)
        return LedgerEntryViewHolder(view)
    }

    override fun onBindViewHolder(holder: LedgerEntryViewHolder, position: Int) {
        val entry = getItem(position)
        holder.bind(entry)
    }

    class LedgerEntryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val descriptionTextView: TextView = itemView.findViewById(R.id.entry_description)
        private val debitTextView: TextView = itemView.findViewById(R.id.entry_debit)
        private val creditTextView: TextView = itemView.findViewById(R.id.entry_credit)

        fun bind(entry: JournalEntry) {
            // In a real app, we'd fetch the transaction description. For now, show the ID.
            descriptionTextView.text = "Transaction #${entry.transactionId}"
            val format = NumberFormat.getCurrencyInstance()

            if (entry.debit > BigDecimal.ZERO) {
                debitTextView.text = format.format(entry.debit)
                creditTextView.text = ""
            } else {
                debitTextView.text = ""
                creditTextView.text = format.format(entry.credit)
            }
        }
    }
}

class LedgerEntryDiffCallback : DiffUtil.ItemCallback<JournalEntry>() {
    override fun areItemsTheSame(oldItem: JournalEntry, newItem: JournalEntry): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: JournalEntry, newItem: JournalEntry): Boolean {
        return oldItem == newItem
    }
}
