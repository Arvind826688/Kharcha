package com.example.kharcha.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.kharcha.data.dao.CategoryDao
import com.example.kharcha.data.dao.ExpenseDao
import com.example.kharcha.data.dao.TransactionDao
import com.example.kharcha.data.model.CategoryEntity
import com.example.kharcha.data.model.ExpenseEntity
import com.example.kharcha.data.model.TransactionEntity

/**
 * Room database for Kharcha app.
 * Contains transactions, expenses and categories tables.
 */
@Database(
    entities = [TransactionEntity::class, CategoryEntity::class, ExpenseEntity::class],
    version = 3,
    exportSchema = true
)
abstract class KharchaDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao
}
