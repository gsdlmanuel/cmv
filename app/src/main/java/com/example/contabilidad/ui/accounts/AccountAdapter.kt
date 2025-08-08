package com.example.contabilidad.ui.accounts

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.contabilidad.R
import com.example.contabilidad.data.database.model.Account
import java.text.NumberFormat

class AccountAdapter(private val onItemClicked: (Account) -> Unit) : ListAdapter<Account, AccountAdapter.AccountViewHolder>(AccountDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AccountViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.account_list_item, parent, false)
        return AccountViewHolder(view)
    }

    override fun onBindViewHolder(holder: AccountViewHolder, position: Int) {
        val account = getItem(position)
        holder.itemView.setOnClickListener {
            onItemClicked(account)
        }
        holder.bind(account)
    }

    class AccountViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.account_name)
        private val typeTextView: TextView = itemView.findViewById(R.id.account_type)
        private val balanceTextView: TextView = itemView.findViewById(R.id.account_balance)

        fun bind(account: Account) {
            nameTextView.text = account.name
            typeTextView.text = account.type.name.replaceFirstChar { it.uppercase() }

            val format: NumberFormat = NumberFormat.getCurrencyInstance()
            balanceTextView.text = format.format(account.balance)
        }
    }
}

class AccountDiffCallback : DiffUtil.ItemCallback<Account>() {
    override fun areItemsTheSame(oldItem: Account, newItem: Account): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Account, newItem: Account): Boolean {
        return oldItem == newItem
    }
}
