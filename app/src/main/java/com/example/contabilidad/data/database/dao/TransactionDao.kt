package com.example.contabilidad.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.contabilidad.data.database.model.JournalEntry
import com.example.contabilidad.data.database.model.JournalTransaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: JournalTransaction): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntries(entries: List<JournalEntry>)

    @Transaction
    suspend fun insertFullTransaction(transaction: JournalTransaction, entries: List<JournalEntry>) {
        val transactionId = insertTransaction(transaction)
        val entriesWithTransactionId = entries.map { it.copy(transactionId = transactionId) }
        insertJournalEntries(entriesWithTransactionId)
    }

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<JournalTransaction>>

    @Query("SELECT * FROM journal_entries WHERE transaction_id = :transactionId")
    fun getEntriesForTransaction(transactionId: Long): Flow<List<JournalEntry>>

    @Query("SELECT * FROM journal_entries WHERE account_id = :accountId ORDER BY id DESC")
    fun getEntriesForAccount(accountId: Long): Flow<List<JournalEntry>>
}
