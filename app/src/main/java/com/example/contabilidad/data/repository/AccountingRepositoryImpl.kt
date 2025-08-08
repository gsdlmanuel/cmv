package com.example.contabilidad.data.repository

import androidx.room.withTransaction
import com.example.contabilidad.data.database.AppDatabase
import com.example.contabilidad.data.database.model.Account
import com.example.contabilidad.data.database.model.AccountType
import com.example.contabilidad.data.database.model.JournalEntry
import com.example.contabilidad.data.database.model.JournalTransaction
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.util.Date

import com.example.contabilidad.data.database.model.InventoryItem

class AccountingRepositoryImpl(
    private val db: AppDatabase
) : AccountingRepository {

    private val accountDao = db.accountDao()
    private val transactionDao = db.transactionDao()
    private val inventoryItemDao = db.inventoryItemDao()

    override fun getAllAccounts(): Flow<List<Account>> {
        return accountDao.getAllAccounts()
    }

    override suspend fun createAccount(name: String, type: AccountType) {
        val newAccount = Account(
            name = name,
            type = type,
            balance = BigDecimal.ZERO
        )
        accountDao.insert(newAccount)
    }

    override suspend fun postTransaction(description: String, entries: List<JournalEntry>, date: Date) {
        // 1. Validate the transaction
        validateTransaction(entries)

        // 2. Create the transaction object
        val transaction = JournalTransaction(
            description = description,
            date = date
        )

        // 3. Execute in a database transaction to ensure atomicity
        db.withTransaction {
            val transactionId = transactionDao.insertTransaction(transaction)
            val entriesWithId = entries.map { it.copy(transactionId = transactionId) }
            transactionDao.insertJournalEntries(entriesWithId)

            entriesWithId.forEach { entry ->
                val account = accountDao.getAccountByIdSuspend(entry.accountId)
                requireNotNull(account) { "Account with id ${entry.accountId} not found." }
                val newBalance = calculateNewBalance(account, entry.debit, entry.credit)
                accountDao.update(account.copy(balance = newBalance))
            }
        }
    }

    private fun validateTransaction(entries: List<JournalEntry>) {
        require(entries.size >= 2) { "A transaction must have at least two entries." }

        val totalDebits = entries.fold(BigDecimal.ZERO) { sum, entry -> sum + entry.debit }
        val totalCredits = entries.fold(BigDecimal.ZERO) { sum, entry -> sum + entry.credit }

        require(totalDebits == totalCredits) { "Transaction is unbalanced. Debits ($totalDebits) do not equal Credits ($totalCredits)." }
    }

    private fun calculateNewBalance(account: Account, debit: BigDecimal, credit: BigDecimal): BigDecimal {
        return when (account.type) {
            AccountType.ASSET, AccountType.EXPENSE -> account.balance + debit - credit
            AccountType.LIABILITY, AccountType.EQUITY, AccountType.REVENUE -> account.balance - debit + credit
        }
    }

    override fun getEntriesForAccount(accountId: Long): Flow<List<JournalEntry>> {
        return transactionDao.getEntriesForAccount(accountId)
    }

    override fun getAccountById(accountId: Long): Flow<Account?> {
        return accountDao.getAccountById(accountId)
    }

    override fun getAllInventoryItems(): Flow<List<InventoryItem>> {
        return inventoryItemDao.getAllItems()
    }

    override suspend fun addInventoryItem(name: String, description: String, quantity: Int, unitCost: BigDecimal) {
        val newItem = InventoryItem(
            name = name,
            description = description,
            quantity = quantity,
            unitCost = unitCost
import com.example.contabilidad.data.database.model.JournalTransaction
import java.util.Date

// ...

        )
        inventoryItemDao.insert(newItem)
    }

    override suspend fun purchaseInventory(itemId: Long, quantity: Int, unitCost: BigDecimal, paymentAccountId: Long) {
        db.withTransaction {
            // 1. Update inventory item
            val item = inventoryItemDao.getItemByIdSuspend(itemId)
            requireNotNull(item) { "Inventory item not found" }
            val updatedItem = item.copy(quantity = item.quantity + quantity)
            inventoryItemDao.update(updatedItem)

            // 2. Post accounting transaction
            val totalCost = unitCost * quantity.toBigDecimal()
            val inventoryAssetAccountId = 1L // Convention: 'Inventory' account is ID 1
            val purchaseEntries = listOf(
                JournalEntry(debit = totalCost, credit = BigDecimal.ZERO, accountId = inventoryAssetAccountId, transactionId = 0),
                JournalEntry(debit = BigDecimal.ZERO, credit = totalCost, accountId = paymentAccountId, transactionId = 0)
            )
            postTransaction("Purchase of ${item.name}", purchaseEntries, Date())
        }
    }

    override suspend fun sellInventory(itemId: Long, quantity: Int, salePrice: BigDecimal, cashAccountId: Long, accountsReceivableAccountId: Long, salesRevenueAccountId: Long, cogsAccountId: Long) {
        db.withTransaction {
            // 1. Update inventory item
            val item = inventoryItemDao.getItemByIdSuspend(itemId)
            requireNotNull(item) { "Inventory item not found" }
            require(item.quantity >= quantity) { "Not enough inventory to sell" }
            val updatedItem = item.copy(quantity = item.quantity - quantity)
            inventoryItemDao.update(updatedItem)

            // 2. Post transaction for the sale revenue
            val totalRevenue = salePrice * quantity.toBigDecimal()
            val salesEntries = listOf(
                JournalEntry(debit = totalRevenue, credit = BigDecimal.ZERO, accountId = cashAccountId, transactionId = 0), // Assuming cash sale
                JournalEntry(debit = BigDecimal.ZERO, credit = totalRevenue, accountId = salesRevenueAccountId, transactionId = 0)
            )
            postTransaction("Sale of ${item.name}", salesEntries, Date())

            // 3. Post transaction for the cost of goods sold
            val totalCost = item.unitCost * quantity.toBigDecimal()
            val inventoryAssetAccountId = 1L // Convention: 'Inventory' account is ID 1
            val cogsEntries = listOf(
                JournalEntry(debit = totalCost, credit = BigDecimal.ZERO, accountId = cogsAccountId, transactionId = 0),
                JournalEntry(debit = BigDecimal.ZERO, credit = totalCost, accountId = inventoryAssetAccountId, transactionId = 0)
            )
            postTransaction("Cost of goods sold for ${item.name}", cogsEntries, Date())
        }
    }
}
