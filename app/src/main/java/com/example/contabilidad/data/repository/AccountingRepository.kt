package com.example.contabilidad.data.repository

import com.example.contabilidad.data.database.model.Account
import com.example.contabilidad.data.database.model.AccountType
import com.example.contabilidad.data.database.model.JournalEntry
import com.example.contabilidad.data.database.model.JournalTransaction
import kotlinx.coroutines.flow.Flow
import java.util.Date

/**
 * Interface for the main repository that handles all accounting business logic.
 */
interface AccountingRepository {

    /**
     * Retrieves all accounts from the database.
     */
    fun getAllAccounts(): Flow<List<Account>>

    /**
     * Creates a new account.
     */
    suspend fun createAccount(name: String, type: AccountType)

    /**
     * Posts a new financial transaction, ensuring it's balanced and updating account balances.
     *
     * @param description A description of the transaction.
     * @param entries A list of journal entries (debits and credits).
     * @param date The date of the transaction.
     */
    suspend fun postTransaction(description: String, entries: List<JournalEntry>, date: Date)

    /**
     * Retrieves all journal entries for a specific account.
     */
    fun getEntriesForAccount(accountId: Long): Flow<List<JournalEntry>>

    /**
     * Retrieves a single account by its ID.
     */
    fun getAccountById(accountId: Long): Flow<Account?>

    /**
     * Retrieves all inventory items from the database.
     */
    fun getAllInventoryItems(): Flow<List<com.example.contabilidad.data.database.model.InventoryItem>>

    /**
     * Adds a new inventory item.
     */
    suspend fun addInventoryItem(name: String, description: String, quantity: Int, unitCost: java.math.BigDecimal)

    /**
     * Records the purchase of inventory, updating item quantity and posting a transaction.
     */
    suspend fun purchaseInventory(itemId: Long, quantity: Int, unitCost: java.math.BigDecimal, paymentAccountId: Long)

    /**
     * Records the sale of inventory, updating item quantity and posting transactions for revenue and COGS.
     */
    suspend fun sellInventory(itemId: Long, quantity: Int, salePrice: java.math.BigDecimal, cashAccountId: Long, accountsReceivableAccountId: Long, salesRevenueAccountId: Long, cogsAccountId: Long)
}
