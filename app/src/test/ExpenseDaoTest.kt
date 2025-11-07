package com.example.kharcha

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.kharcha.data.dao.ExpenseDao
import com.example.kharcha.data.db.KharchaDatabase
import com.example.kharcha.data.model.ExpenseEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class ExpenseDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var expenseDao: ExpenseDao
    private lateinit var db: KharchaDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, KharchaDatabase::class.java
        ).build()
        expenseDao = db.expenseDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun insertAndGetExpense() = runTest {
        val expense = ExpenseEntity(1, "Food", 50.0, System.currentTimeMillis(), "Lunch", "Cash", false)
        expenseDao.insertExpense(expense)
        val allExpenses = expenseDao.getAllExpenses().first()
        assertEquals(allExpenses[0], expense)
    }

    @Test
    @Throws(Exception::class)
    fun insertAndGetExpenses() = runTest {
        val expense1 = ExpenseEntity(1, "Food", 50.0, System.currentTimeMillis(), "Lunch", "Cash", false)
        val expense2 = ExpenseEntity(2, "Transport", 20.0, System.currentTimeMillis(), "Bus", "Card", false)
        expenseDao.insertExpenses(listOf(expense1, expense2))
        val allExpenses = expenseDao.getAllExpenses().first()
        assertEquals(allExpenses.size, 2)
    }

    @Test
    @Throws(Exception::class)
    fun updateAndGetExpense() = runTest {
        val expense = ExpenseEntity(1, "Food", 50.0, System.currentTimeMillis(), "Lunch", "Cash", false)
        expenseDao.insertExpense(expense)
        val updatedExpense = ExpenseEntity(1, "Food", 60.0, System.currentTimeMillis(), "Dinner", "Cash", false)
        expenseDao.updateExpense(updatedExpense)
        val allExpenses = expenseDao.getAllExpenses().first()
        assertEquals(allExpenses[0], updatedExpense)
    }

    @Test
    @Throws(Exception::class)
    fun deleteAndGetExpense() = runTest {
        val expense = ExpenseEntity(1, "Food", 50.0, System.currentTimeMillis(), "Lunch", "Cash", false)
        expenseDao.insertExpense(expense)
        expenseDao.deleteExpense(expense)
        val allExpenses = expenseDao.getAllExpenses().first()
        assertTrue(allExpenses.isEmpty())
    }

    @Test
    @Throws(Exception::class)
    fun getExpensesByDateRange() = runTest {
        val time = System.currentTimeMillis()
        val expense1 = ExpenseEntity(1, "Food", 50.0, time, "Lunch", "Cash", false)
        val expense2 = ExpenseEntity(2, "Transport", 20.0, time - 100000, "Bus", "Card", false)
        expenseDao.insertExpenses(listOf(expense1, expense2))
        val expenses = expenseDao.getExpensesByDateRange(time - 50000, time + 50000).first()
        assertEquals(expenses.size, 1)
        assertEquals(expenses[0], expense1)
    }
    
    @Test
    @Throws(Exception::class)
    fun searchExpenses() = runTest {
        val expense1 = ExpenseEntity(1, "Food", 50.0, System.currentTimeMillis(), "Lunch with friends", "Cash", false)
        val expense2 = ExpenseEntity(2, "Transport", 20.0, System.currentTimeMillis(), "Bus to home", "Card", false)
        expenseDao.insertExpenses(listOf(expense1, expense2))
        val expenses = expenseDao.searchExpenses("friends").first()
        assertEquals(expenses.size, 1)
        assertEquals(expenses[0], expense1)
    }

    @Test
    @Throws(Exception::class)
    fun getRecurringExpenses() = runTest {
        val expense1 = ExpenseEntity(1, "Food", 50.0, System.currentTimeMillis(), "Lunch", "Cash", true)
        val expense2 = ExpenseEntity(2, "Transport", 20.0, System.currentTimeMillis(), "Bus", "Card", false)
        expenseDao.insertExpenses(listOf(expense1, expense2))
        val expenses = expenseDao.getRecurringExpenses()
        assertEquals(expenses.size, 1)
        assertEquals(expenses[0], expense1)
    }
    
    @Test
    @Throws(Exception::class)
    fun getTotalByDateRange() = runTest {
        val time = System.currentTimeMillis()
        val expense1 = ExpenseEntity(1, "Food", 50.0, time, "Lunch", "Cash", false)
        val expense2 = ExpenseEntity(2, "Transport", 20.0, time - 100000, "Bus", "Card", false)
        val expense3 = ExpenseEntity(3, "Food", 30.0, time, "Snacks", "Cash", false)
        expenseDao.insertExpenses(listOf(expense1, expense2, expense3))
        val total = expenseDao.getTotalByDateRange(time - 50000, time + 50000).first()
        assertEquals(total, 80.0, 0.0)
    }

    @Test
    @Throws(Exception::class)
    fun getCategoryTotals() = runTest {
        val time = System.currentTimeMillis()
        val expense1 = ExpenseEntity(1, "Food", 50.0, time, "Lunch", "Cash", false)
        val expense2 = ExpenseEntity(2, "Transport", 20.0, time, "Bus", "Card", false)
        val expense3 = ExpenseEntity(3, "Food", 30.0, time, "Snacks", "Cash", false)
        expenseDao.insertExpenses(listOf(expense1, expense2, expense3))
        val categoryTotals = expenseDao.getCategoryTotals(time - 50000, time + 50000).first()
        assertEquals(categoryTotals.size, 2)
        assertEquals(categoryTotals.find { it.category == "Food" }?.total, 80.0, 0.0)
        assertEquals(categoryTotals.find { it.category == "Transport" }?.total, 20.0, 0.0)
    }

    @Test
    @Throws(Exception::class)
    fun deleteAllExpenses() = runTest {
        val expense1 = ExpenseEntity(1, "Food", 50.0, System.currentTimeMillis(), "Lunch", "Cash", false)
        val expense2 = ExpenseEntity(2, "Transport", 20.0, System.currentTimeMillis(), "Bus", "Card", false)
        expenseDao.insertExpenses(listOf(expense1, expense2))
        expenseDao.deleteAllExpenses()
        val allExpenses = expenseDao.getAllExpenses().first()
        assertTrue(allExpenses.isEmpty())
    }
}
