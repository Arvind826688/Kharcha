package com.example.kharcha.repository

import com.example.kharcha.data.dao.ExpenseDao
import com.example.kharcha.data.model.ExpenseEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ExpenseRepository @Inject constructor(private val expenseDao: ExpenseDao) {

    fun getAllExpenses(): Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()

    suspend fun getRecurringExpenses(): List<ExpenseEntity> = expenseDao.getRecurringExpenses()

    suspend fun insertExpenses(expenses: List<ExpenseEntity>) {
        expenseDao.insertExpenses(expenses)
    }

    suspend fun updateExpense(expense: ExpenseEntity) {
        expenseDao.updateExpense(expense)
    }
}
