package com.example.contabilidad.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.contabilidad.data.database.dao.AccountDao
import com.example.contabilidad.data.database.dao.InventoryItemDao
import com.example.contabilidad.data.database.dao.TransactionDao
import com.example.contabilidad.data.database.model.Account
import com.example.contabilidad.data.database.model.InventoryItem
import com.example.contabilidad.data.database.model.JournalEntry
import com.example.contabilidad.data.database.model.JournalTransaction

@Database(
    entities = [
        Account::class,
        InventoryItem::class,
        JournalTransaction::class,
        JournalEntry::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao
    abstract fun inventoryItemDao(): InventoryItemDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "contabilidad_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
