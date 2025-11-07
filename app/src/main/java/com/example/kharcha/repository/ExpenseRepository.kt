package com.example.kharcha.repository

import com.example.kharcha.data.dao.CategoryTotal
import com.example.kharcha.data.dao.ExpenseDao
import com.example.kharcha.data.model.ExpenseEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for expense data operations.
 * Provides abstraction layer between ViewModel and DAO.
 */
@Singleton
class ExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao
) {

    fun getAllExpenses(): Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()

    fun getExpensesByDateRange(startTime: Long, endTime: Long): Flow<List<ExpenseEntity>> =
        expenseDao.getExpensesByDateRange(startTime, endTime)

    fun searchExpenses(query: String): Flow<List<ExpenseEntity>> =
        expenseDao.searchExpenses(query)

    suspend fun insertExpense(expense: ExpenseEntity): Long =
        expenseDao.insertExpense(expense)

    suspend fun insertExpenses(expenses: List<ExpenseEntity>) =
        expenseDao.insertExpenses(expenses)

    suspend fun updateExpense(expense: ExpenseEntity) =
        expenseDao.updateExpense(expense)

    suspend fun deleteExpense(expense: ExpenseEntity) =
        expenseDao.deleteExpense(expense)

    suspend fun getRecurringExpenses(): List<ExpenseEntity> =
        expenseDao.getRecurringExpenses()

    fun getTotalByDateRange(startTime: Long, endTime: Long): Flow<Double?> =
        expenseDao.getTotalByDateRange(startTime, endTime)

    fun getCategoryTotals(startTime: Long, endTime: Long): Flow<List<CategoryTotal>> =
        expenseDao.getCategoryTotals(startTime, endTime)

    suspend fun deleteAllExpenses() = expenseDao.deleteAllExpenses()
}
