package com.example.kharcha

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.kharcha.data.dao.CategoryTotal
import com.example.kharcha.data.model.ExpenseEntity
import com.example.kharcha.repository.ExpenseRepository
import com.example.kharcha.viewmodel.ExpenseViewModel
import com.example.kharcha.viewmodel.FilterType
import com.example.kharcha.viewmodel.SortType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class ExpenseViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: ExpenseViewModel
    private lateinit var fakeRepository: FakeExpenseRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeExpenseRepository()
        viewModel = ExpenseViewModel(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test initial state`() = runTest {
        assertEquals(FilterType.TODAY, viewModel.filterType.value)
        assertEquals("", viewModel.searchQuery.value)
        assertEquals(SortType.DATE_DESC, viewModel.sortType.value)
    }

    @Test
    fun `test setFilterType`() = runTest {
        viewModel.setFilterType(FilterType.WEEK)
        assertEquals(FilterType.WEEK, viewModel.filterType.value)
    }

    @Test
    fun `test setSearchQuery`() = runTest {
        viewModel.setSearchQuery("test")
        assertEquals("test", viewModel.searchQuery.value)
    }

    @Test
    fun `test setSortType`() = runTest {
        viewModel.setSortType(SortType.AMOUNT_ASC)
        assertEquals(SortType.AMOUNT_ASC, viewModel.sortType.value)
    }

    @Test
    fun `test addExpense`() = runTest {
        val expense = ExpenseEntity(1, "Food", 50.0, System.currentTimeMillis(), "Lunch", "Cash", false)
        viewModel.addExpense(expense)
        val expenses = fakeRepository.getAllExpenses().first()
        assertEquals(1, expenses.size)
        assertEquals(expense, expenses[0])
    }

    @Test
    fun `test updateExpense`() = runTest {
        val expense = ExpenseEntity(1, "Food", 50.0, System.currentTimeMillis(), "Lunch", "Cash", false)
        fakeRepository.insertExpense(expense)
        val updatedExpense = expense.copy(amount = 60.0)
        viewModel.updateExpense(updatedExpense)
        val expenses = fakeRepository.getAllExpenses().first()
        assertEquals(1, expenses.size)
        assertEquals(updatedExpense, expenses[0])
    }

    @Test
    fun `test deleteExpense`() = runTest {
        val expense = ExpenseEntity(1, "Food", 50.0, System.currentTimeMillis(), "Lunch", "Cash", false)
        fakeRepository.insertExpense(expense)
        viewModel.deleteExpense(expense)
        val expenses = fakeRepository.getAllExpenses().first()
        assertEquals(0, expenses.size)
    }
}

class FakeExpenseRepository : ExpenseRepository(expenseDao = throw NotImplementedError()) {

    private val _expenses = MutableSharedFlow<List<ExpenseEntity>>(replay = 1)
    private val expenses: MutableList<ExpenseEntity> = mutableListOf()

    init {
        _expenses.tryEmit(expenses)
    }

    override fun getAllExpenses(): Flow<List<ExpenseEntity>> = _expenses.asSharedFlow()

    override fun getExpensesByDateRange(startTime: Long, endTime: Long): Flow<List<ExpenseEntity>> {
        return flowOf(expenses.filter { it.timestamp in startTime..endTime })
    }

    override fun searchExpenses(query: String): Flow<List<ExpenseEntity>> {
        return flowOf(expenses.filter { it.category.contains(query, true) || it.note.contains(query, true) })
    }

    override suspend fun insertExpense(expense: ExpenseEntity): Long {
        expenses.add(expense)
        _expenses.tryEmit(expenses)
        return expense.id
    }

    override suspend fun insertExpenses(expenses: List<ExpenseEntity>) {
        this.expenses.addAll(expenses)
        _expenses.tryEmit(this.expenses)
    }

    override suspend fun updateExpense(expense: ExpenseEntity) {
        val index = expenses.indexOfFirst { it.id == expense.id }
        if (index != -1) {
            expenses[index] = expense
            _expenses.tryEmit(expenses)
        }
    }

    override suspend fun deleteExpense(expense: ExpenseEntity) {
        expenses.remove(expense)
        _expenses.tryEmit(expenses)
    }

    override suspend fun getRecurringExpenses(): List<ExpenseEntity> {
        return expenses.filter { it.isRecurring }
    }

    override fun getTotalByDateRange(startTime: Long, endTime: Long): Flow<Double?> {
        return flowOf(expenses.filter { it.timestamp in startTime..endTime }.sumOf { it.amount })
    }

    override fun getCategoryTotals(startTime: Long, endTime: Long): Flow<List<CategoryTotal>> {
        return flowOf(
            expenses.filter { it.timestamp in startTime..endTime }
                .groupBy { it.category }
                .map { (category, expenses) ->
                    CategoryTotal(category, expenses.sumOf { it.amount })
                }
        )
    }

    override suspend fun deleteAllExpenses() {
        expenses.clear()
        _expenses.tryEmit(expenses)
    }
}