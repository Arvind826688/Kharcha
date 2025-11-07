package com.example.kharcha.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.dao.CategoryTotal
import com.example.kharcha.data.model.ExpenseEntity
import com.example.kharcha.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

/**
 * ViewModel for managing expense data and UI state.
 */
@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _filterType = MutableStateFlow(FilterType.TODAY)
    val filterType = _filterType.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortType = MutableStateFlow(SortType.DATE_DESC)
    val sortType = _sortType.asStateFlow()

    val expenses: Flow<List<ExpenseEntity>> = combine(
        _filterType,
        _searchQuery,
        _sortType
    ) { filter, query, sort ->
        Triple(filter, query, sort)
    }.flatMapLatest { (filter, query, sort) ->
        if (query.isNotEmpty()) {
            repository.searchExpenses(query).map { sortExpenses(it, sort) }
        } else {
            val (start, end) = getDateRangeForFilter(filter)
            repository.getExpensesByDateRange(start, end).map { sortExpenses(it, sort) }
        }
    }

    val totalAmount: Flow<Double> = expenses.map { list ->
        list.sumOf { it.amount }
    }

    fun setFilterType(type: FilterType) {
        _filterType.value = type
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortType(type: SortType) {
        _sortType.value = type
    }

    fun addExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.insertExpense(expense)
        }
    }

    fun updateExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun getCategoryTotals(startTime: Long, endTime: Long): Flow<List<CategoryTotal>> =
        repository.getCategoryTotals(startTime, endTime)

    private fun sortExpenses(expenses: List<ExpenseEntity>, sortType: SortType): List<ExpenseEntity> {
        return when (sortType) {
            SortType.DATE_DESC -> expenses.sortedByDescending { it.timestamp }
            SortType.DATE_ASC -> expenses.sortedBy { it.timestamp }
            SortType.AMOUNT_DESC -> expenses.sortedByDescending { it.amount }
            SortType.AMOUNT_ASC -> expenses.sortedBy { it.amount }
        }
    }

    private fun getDateRangeForFilter(filter: FilterType): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        val endTime = System.currentTimeMillis()

        return when (filter) {
            FilterType.TODAY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                Pair(calendar.timeInMillis, endTime)
            }
            FilterType.WEEK -> {
                calendar.add(Calendar.DAY_OF_YEAR, -7)
                Pair(calendar.timeInMillis, endTime)
            }
            FilterType.MONTH -> {
                calendar.add(Calendar.MONTH, -1)
                Pair(calendar.timeInMillis, endTime)
            }
            FilterType.ALL -> Pair(0L, endTime)
        }
    }
}
