package com.example.contabilidad.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.contabilidad.data.database.AppDatabase
import com.example.contabilidad.data.database.model.Account
import com.example.contabilidad.data.database.model.AccountType
import com.example.contabilidad.data.database.model.InventoryItem
import com.example.contabilidad.data.database.model.JournalEntry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.math.BigDecimal
import java.util.Date

@RunWith(AndroidJUnit4::class)
class AccountingRepositoryImplTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: AccountingRepository

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        repository = AccountingRepositoryImpl(db)
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun postTransaction_shouldUpdateAccountBalances_whenTransactionIsBalanced() = runBlocking {
        // Arrange
        val cashAccount = Account(id = 1, name = "Cash", type = AccountType.ASSET, balance = BigDecimal(1000))
        val expenseAccount = Account(id = 2, name = "Office Supplies", type = AccountType.EXPENSE, balance = BigDecimal.ZERO)
        db.accountDao().insert(cashAccount)
        db.accountDao().insert(expenseAccount)

        val entries = listOf(
            JournalEntry(accountId = 2, debit = BigDecimal(50), credit = BigDecimal.ZERO, transactionId = 0),
            JournalEntry(accountId = 1, debit = BigDecimal.ZERO, credit = BigDecimal(50), transactionId = 0)
        )

        // Act
        repository.postTransaction("Bought supplies", entries, Date())

        // Assert
        val updatedCash = db.accountDao().getAccountByIdSuspend(1)
        val updatedExpense = db.accountDao().getAccountByIdSuspend(2)
        assertEquals(BigDecimal("950.0"), updatedCash?.balance) // Use string constructor for precision
        assertEquals(BigDecimal("50.0"), updatedExpense?.balance)
    }

    @Test(expected = IllegalArgumentException::class)
    fun postTransaction_shouldThrowException_whenTransactionIsUnbalanced() = runBlocking {
        // Arrange
        val cashAccount = Account(id = 1, name = "Cash", type = AccountType.ASSET, balance = BigDecimal(1000))
        db.accountDao().insert(cashAccount)
        val entries = listOf(
            JournalEntry(accountId = 1, debit = BigDecimal(50), credit = BigDecimal.ZERO, transactionId = 0)
        )

        // Act
        repository.postTransaction("Unbalanced", entries, Date())

        // Assert: Exception is expected
    }

    @Test
    fun purchaseInventory_shouldUpdateInventoryAndPostTransaction() = runBlocking {
        // Arrange
        val inventoryAccount = Account(id = 1, name = "Inventory", type = AccountType.ASSET, balance = BigDecimal.ZERO)
        val cashAccount = Account(id = 2, name = "Cash", type = AccountType.ASSET, balance = BigDecimal(1000))
        db.accountDao().insert(inventoryAccount)
        db.accountDao().insert(cashAccount)
        val item = InventoryItem(id = 1, name = "Test Item", description = "", quantity = 10, unitCost = BigDecimal(10))
        db.inventoryItemDao().insert(item)

        // Act
        repository.purchaseInventory(1L, 5, BigDecimal(10), 2L)

        // Assert
        val updatedItem = db.inventoryItemDao().getItemByIdSuspend(1)
        val updatedInventoryAccount = db.accountDao().getAccountByIdSuspend(1)
        val updatedCashAccount = db.accountDao().getAccountByIdSuspend(2)

        assertEquals(15, updatedItem?.quantity)
        assertEquals(BigDecimal("50.0"), updatedInventoryAccount?.balance)
        assertEquals(BigDecimal("950.0"), updatedCashAccount?.balance)
    }

    @Test
    fun sellInventory_shouldUpdateInventoryAndPostAllTransactions() = runBlocking {
        // Arrange
        val inventoryAccount = Account(id = 1, name = "Inventory", type = AccountType.ASSET, balance = BigDecimal(100))
        val cashAccount = Account(id = 2, name = "Cash", type = AccountType.ASSET, balance = BigDecimal(1000))
        val salesRevenueAccount = Account(id = 4, name = "Sales Revenue", type = AccountType.REVENUE, balance = BigDecimal.ZERO)
        val cogsAccount = Account(id = 5, name = "COGS", type = AccountType.EXPENSE, balance = BigDecimal.ZERO)
        db.accountDao().insert(inventoryAccount)
        db.accountDao().insert(cashAccount)
        db.accountDao().insert(salesRevenueAccount)
        db.accountDao().insert(cogsAccount)
        val item = InventoryItem(id = 1, name = "Test Item", description = "", quantity = 10, unitCost = BigDecimal(10))
        db.inventoryItemDao().insert(item)

        // Act
        repository.sellInventory(1L, 2, BigDecimal(25), 2L, 0L, 4L, 5L)

        // Assert
        val updatedItem = db.inventoryItemDao().getItemByIdSuspend(1)
        assertEquals(8, updatedItem?.quantity)

        val updatedInventory = db.accountDao().getAccountByIdSuspend(1)
        val updatedCash = db.accountDao().getAccountByIdSuspend(2)
        val updatedSales = db.accountDao().getAccountByIdSuspend(4)
        val updatedCogs = db.accountDao().getAccountByIdSuspend(5)

        assertEquals(BigDecimal("80.0"), updatedInventory?.balance) // 100 - (2 * 10)
        assertEquals(BigDecimal("1050.0"), updatedCash?.balance) // 1000 + (2 * 25)
        assertEquals(BigDecimal("50.0"), updatedSales?.balance) // 0 + (2 * 25)
        assertEquals(BigDecimal("20.0"), updatedCogs?.balance) // 0 + (2 * 10)
    }
}
