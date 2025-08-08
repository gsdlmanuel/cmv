package com.example.contabilidad.data.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.util.Date

@Entity(tableName = "transactions")
data class JournalTransaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Date,
    val description: String
)

@Entity(
    tableName = "journal_entries",
    foreignKeys = [
        ForeignKey(
            entity = JournalTransaction::class,
            parentColumns = ["id"],
            childColumns = ["transaction_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Account::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.RESTRICT // Don't allow deleting an account if it has entries
        )
    ]
)
data class JournalEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "transaction_id", index = true)
    val transactionId: Long,
    @ColumnInfo(name = "account_id", index = true)
    val accountId: Long,
    val debit: BigDecimal,
    val credit: BigDecimal
) {
    init {
        require(debit >= BigDecimal.ZERO && credit >= BigDecimal.ZERO) { "Debit and credit must not be negative" }
        require(debit == BigDecimal.ZERO || credit == BigDecimal.ZERO) { "Either debit or credit must be zero" }
    }
}
