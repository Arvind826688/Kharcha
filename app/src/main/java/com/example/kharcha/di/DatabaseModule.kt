package com.example.kharcha.di

import android.content.Context
import androidx.room.Room
import com.example.kharcha.data.dao.CategoryDao
import com.example.kharcha.data.dao.ExpenseDao
import com.example.kharcha.data.dao.TransactionDao
import com.example.kharcha.data.db.KharchaDatabase
import com.example.kharcha.ml.ExpensePredictor
import com.example.kharcha.repository.ExpenseRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module providing database dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KharchaDatabase {
        return Room.databaseBuilder(
            context,
            KharchaDatabase::class.java,
            "kharcha_database"
        )
            .addMigrations(KharchaDatabase.MIGRATION_3_4)
            .build()
    }

    @Provides
    @Singleton
    fun provideTransactionDao(database: KharchaDatabase): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    @Singleton
    fun provideCategoryDao(database: KharchaDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    @Singleton
    fun provideExpenseDao(database: KharchaDatabase): ExpenseDao {
        return database.expenseDao()
    }

    @Provides
    @Singleton
    fun provideExpenseRepository(expenseDao: ExpenseDao): ExpenseRepository {
        return ExpenseRepository(expenseDao)
    }

    @Provides
    @Singleton
    fun provideExpensePredictor(): ExpensePredictor {
        return ExpensePredictor()
    }
}
