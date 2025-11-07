package com.example.kharcha.repository

import com.example.kharcha.data.dao.CategoryTotal
import com.example.kharcha.data.dao.TransactionDao
import com.example.kharcha.data.model.TransactionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for transaction data operations.
 * Provides abstraction layer between ViewModel and DAO.
 */
@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {

    fun getAllTransactions(): Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()

    fun getAllExpenses(): Flow<List<TransactionEntity>> = transactionDao.getAllExpenses()

    fun getAllIncomes(): Flow<List<TransactionEntity>> = transactionDao.getAllIncomes()

    fun getTransactionsByDateRange(startTime: Long, endTime: Long): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByDateRange(startTime, endTime)

    fun searchTransactions(query: String): Flow<List<TransactionEntity>> =
        transactionDao.searchTransactions(query)

    suspend fun insertTransaction(transaction: TransactionEntity): Long =
        transactionDao.insertTransaction(transaction)

    suspend fun insertTransactions(transactions: List<TransactionEntity>) =
        transactionDao.insertTransactions(transactions)

    suspend fun updateTransaction(transaction: TransactionEntity) =
        transactionDao.updateTransaction(transaction)

    suspend fun deleteTransaction(transaction: TransactionEntity) =
        transactionDao.deleteTransaction(transaction)

    suspend fun getRecurringTransactions(): List<TransactionEntity> =
        transactionDao.getRecurringTransactions()

    fun getTotalExpensesByDateRange(startTime: Long, endTime: Long): Flow<Double?> =
        transactionDao.getTotalExpensesByDateRange(startTime, endTime)

    fun getTotalIncomesByDateRange(startTime: Long, endTime: Long): Flow<Double?> =
        transactionDao.getTotalIncomesByDateRange(startTime, endTime)

    fun getCategoryExpenseTotals(startTime: Long, endTime: Long): Flow<List<CategoryTotal>> =
        transactionDao.getCategoryExpenseTotals(startTime, endTime)

    fun getCategoryIncomeTotals(startTime: Long, endTime: Long): Flow<List<CategoryTotal>> =
        transactionDao.getCategoryIncomeTotals(startTime, endTime)

    suspend fun deleteAllTransactions() = transactionDao.deleteAllTransactions()
}
