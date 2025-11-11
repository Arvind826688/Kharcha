package com.kharcha.app

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kharcha.app.data.database.KharchaDatabase
import com.kharcha.app.data.database.Migrations
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {

    private val TEST_DB = "migration-test"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        KharchaDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    @Throws(IOException::class)
    fun migrateOldToNew() {
        helper.createDatabase(TEST_DB, 0).apply {
            execSQL("""
                CREATE TABLE IF NOT EXISTS expenses (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    amount REAL NOT NULL,
                    category TEXT NOT NULL,
                    note TEXT NOT NULL,
                    timestamp INTEGER NOT NULL,
                    currency TEXT NOT NULL,
                    isRecurring INTEGER NOT NULL,
                    recurrenceType TEXT,
                    lastProcessedDate INTEGER
                )
            """)

            execSQL("""
                INSERT INTO expenses (amount, category, note, timestamp, currency, isRecurring, recurrenceType)
                VALUES (100.0, 'Food', 'Lunch', 1234567890000, 'INR', 0, NULL)
            """)

            close()
        }

        Room.databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            KharchaDatabase::class.java,
            TEST_DB
        ).addMigrations(Migrations.MIGRATION_OLD_TO_1).build().apply {
            openHelper.writableDatabase.close()
        }
    }
}
