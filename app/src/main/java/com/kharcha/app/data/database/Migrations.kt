package com.kharcha.app.data.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migrations {

    val MIGRATION_OLD_TO_1 = object : Migration(0, 1) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Check if old expenses table exists
            val cursor = db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='expenses'")
            val hasExpensesTable = cursor.count > 0
            cursor.close()

            if (hasExpensesTable) {
                // Migrate old expenses to new transactions table
                db.execSQL("""
                    INSERT INTO transactions (type, amount, currency, date, categoryId, note, metadata, isRecurring, recurrenceType, lastProcessedDate)
                    SELECT 
                        'EXPENSE',
                        amount,
                        COALESCE(currency, 'INR'),
                        timestamp,
                        (SELECT id FROM categories WHERE name = expenses.category AND type = 'EXPENSE' LIMIT 1),
                        COALESCE(note, ''),
                        '{}',
                        isRecurring,
                        CASE recurrenceType
                            WHEN 'DAILY' THEN 'DAILY'
                            WHEN 'WEEKLY' THEN 'WEEKLY'
                            WHEN 'MONTHLY' THEN 'MONTHLY'
                            ELSE NULL
                        END,
                        lastProcessedDate
                    FROM expenses
                """.trimIndent())

                db.execSQL("DROP TABLE IF EXISTS expenses")
            }
        }
    }
}
