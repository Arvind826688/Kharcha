package com.example.kharcha.di

import android.content.Context
import androidx.room.Room
import com.example.kharcha.data.dao.CategoryDao
import com.example.kharcha.data.dao.ExpenseDao
import com.example.kharcha.data.dao.TransactionDao
import com.example.kharcha.data.db.KharchaDatabase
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
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideTransactionDao(database: KharchaDatabase): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    fun provideCategoryDao(database: KharchaDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    fun provideExpenseDao(database: KharchaDatabase): ExpenseDao {
        return database.expenseDao()
    }
}
