package com.example.kharcha.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 4,
    exportSchema = true
)
abstract class KharchaDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE expenses ADD COLUMN transactionDetails TEXT")
                db.execSQL("ALTER TABLE expenses ADD COLUMN upiRefNo TEXT")
                db.execSQL("ALTER TABLE expenses ADD COLUMN orderId TEXT")
                db.execSQL("ALTER TABLE expenses ADD COLUMN remarks TEXT")
                db.execSQL("ALTER TABLE expenses ADD COLUMN account TEXT")
            }
        }
    }
}
