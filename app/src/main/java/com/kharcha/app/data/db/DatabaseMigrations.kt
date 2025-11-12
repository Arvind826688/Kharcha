package com.kharcha.app.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {
    val MIGRATION_OLD_TO_1 = object : Migration(0, 1) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // This migration simulates moving from old expenses table to new transactions table
            // If old expenses table exists, migrate data
            val cursor = db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='expenses'")
            val oldTableExists = cursor.moveToFirst()
            cursor.close()

            if (oldTableExists) {
                // Create transactions table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        type TEXT NOT NULL,
                        amount REAL NOT NULL,
                        currency TEXT NOT NULL,
                        date TEXT NOT NULL,
                        categoryId INTEGER NOT NULL,
                        accountId INTEGER,
                        note TEXT NOT NULL,
                        metadata TEXT NOT NULL,
                        isRecurring INTEGER NOT NULL DEFAULT 0,
                        recurrenceType TEXT,
                        lastProcessedDate TEXT,
                        FOREIGN KEY(categoryId) REFERENCES categories(id) ON DELETE CASCADE,
                        FOREIGN KEY(accountId) REFERENCES accounts(id) ON DELETE SET NULL
                    )
                """.trimIndent())

                db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_date ON transactions(date)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_categoryId ON transactions(categoryId)")

                // Migrate old expenses to transactions
                db.execSQL("""
                    INSERT INTO transactions (type, amount, currency, date, categoryId, note, metadata, isRecurring, recurrenceType, lastProcessedDate)
                    SELECT
                        'EXPENSE' as type,
                        amount,
                        COALESCE(currency, 'INR') as currency,
                        datetime(timestamp / 1000, 'unixepoch') as date,
                        COALESCE((SELECT id FROM categories WHERE name = expenses.category LIMIT 1), 1) as categoryId,
                        COALESCE(note, '') as note,
                        '{}' as metadata,
                        isRecurring,
                        recurrenceType,
                        CASE WHEN lastProcessedDate IS NOT NULL THEN datetime(lastProcessedDate / 1000, 'unixepoch') ELSE NULL END
                    FROM expenses
                """.trimIndent())

                // Drop old expenses table
                db.execSQL("DROP TABLE IF EXISTS expenses")
            }
        }
    }
}