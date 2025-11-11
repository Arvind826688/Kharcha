package com.example.kharcha.data.dao

import androidx.room.*
import com.example.kharcha.data.model.CategoryTotal
import com.example.kharcha.data.model.TransactionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for transaction operations.
 */
@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE transactionType = 'EXPENSE' ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE transactionType = 'INCOME' ORDER BY timestamp DESC")
    fun getAllIncomes(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    fun getTransactionsByDateRange(startTime: Long, endTime: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE category LIKE '%' || :query || '%' OR note LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchTransactions(query: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE isRecurring = 1")
    suspend fun getRecurringTransactions(): List<TransactionEntity>

    @Query("SELECT SUM(amount) FROM transactions WHERE transactionType = 'EXPENSE' AND timestamp >= :startTime AND timestamp <= :endTime")
    fun getTotalExpensesByDateRange(startTime: Long, endTime: Long): Flow<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE transactionType = 'INCOME' AND timestamp >= :startTime AND timestamp <= :endTime")
    fun getTotalIncomesByDateRange(startTime: Long, endTime: Long): Flow<Double?>

    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE transactionType = 'EXPENSE' AND timestamp >= :startTime AND timestamp <= :endTime GROUP BY category")
    fun getCategoryExpenseTotals(startTime: Long, endTime: Long): Flow<List<CategoryTotal>>

    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE transactionType = 'INCOME' AND timestamp >= :startTime AND timestamp <= :endTime GROUP BY category")
    fun getCategoryIncomeTotals(startTime: Long, endTime: Long): Flow<List<CategoryTotal>>

    @Query("DELETE FROM transactions")
    suspend fun deleteAllTransactions()
}
