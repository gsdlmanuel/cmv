package com.example.contabilidad.ui.transactions

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.contabilidad.R
import com.example.contabilidad.data.database.model.Account
import com.example.contabilidad.data.database.model.JournalEntry
import java.math.BigDecimal

class TransactionEntryAdapter(
    private val onEntryChanged: (Int, JournalEntry) -> Unit
) : ListAdapter<JournalEntry, TransactionEntryAdapter.EntryViewHolder>(EntryDiffCallback()) {

    private var accounts: List<Account> = emptyList()

    fun setAccounts(accounts: List<Account>) {
        this.accounts = accounts
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.transaction_entry_item, parent, false)
        return EntryViewHolder(view)
    }

    override fun onBindViewHolder(holder: EntryViewHolder, position: Int) {
        val entry = getItem(position)
        holder.bind(entry, accounts, onEntryChanged)
    }

    class EntryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val accountSpinner: Spinner = itemView.findViewById(R.id.spinner_account)
        private val debitEditText: EditText = itemView.findViewById(R.id.edit_text_debit)
        private val creditEditText: EditText = itemView.findViewById(R.id.edit_text_credit)

        fun bind(
            entry: JournalEntry,
            accounts: List<Account>,
            onEntryChanged: (Int, JournalEntry) -> Unit
        ) {
            val adapter = ArrayAdapter(itemView.context, android.R.layout.simple_spinner_item, accounts.map { it.name })
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            accountSpinner.adapter = adapter

            debitEditText.setText(if (entry.debit > BigDecimal.ZERO) entry.debit.toPlainString() else "")
            creditEditText.setText(if (entry.credit > BigDecimal.ZERO) entry.credit.toPlainString() else "")

            debitEditText.doOnTextChanged { text, _, _, _ ->
                 val newDebit = text.toString().toBigDecimalOrNull() ?: BigDecimal.ZERO
                 onEntryChanged(adapterPosition, entry.copy(debit = newDebit))
            }
            creditEditText.doOnTextChanged { text, _, _, _ ->
                 val newCredit = text.toString().toBigDecimalOrNull() ?: BigDecimal.ZERO
                 onEntryChanged(adapterPosition, entry.copy(credit = newCredit))
            }
        }
    }
}

class EntryDiffCallback : DiffUtil.ItemCallback<JournalEntry>() {
    override fun areItemsTheSame(oldItem: JournalEntry, newItem: JournalEntry): Boolean {
        return oldItem.id == newItem.id && oldItem.id != 0L
    }

    override fun areContentsTheSame(oldItem: JournalEntry, newItem: JournalEntry): Boolean {
        return oldItem == newItem
    }
}
