package com.example.kharcha.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.dao.CategoryTotal
import com.example.kharcha.data.model.TransactionEntity
import com.example.kharcha.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

/**
 * ViewModel for managing transaction data and UI state.
 */
@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _filterType = MutableStateFlow(FilterType.TODAY)
    val filterType = _filterType.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortType = MutableStateFlow(SortType.DATE_DESC)
    val sortType = _sortType.asStateFlow()

    private val _transactionType = MutableStateFlow(TransactionType.ALL)
    val transactionType = _transactionType.asStateFlow()

    val transactions: Flow<List<TransactionEntity>> = combine(
        _filterType,
        _searchQuery,
        _sortType,
        _transactionType
    ) { filter, query, sort, transactionType ->
        Triple(filter, query, sort)
    }.flatMapLatest { (filter, query, sort) ->
        val (start, end) = getDateRangeForFilter(filter)
        val transactionsFlow = when (_transactionType.value) {
            TransactionType.ALL -> repository.getTransactionsByDateRange(start, end)
            TransactionType.INCOME -> repository.getAllIncomes()
            TransactionType.EXPENSE -> repository.getAllExpenses()
        }

        if (query.isNotEmpty()) {
            repository.searchTransactions(query).map { sortTransactions(it, sort) }
        } else {
            transactionsFlow.map { sortTransactions(it, sort) }
        }
    }

    val totalAmount: Flow<Double> = transactions.map { list ->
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

    fun setTransactionType(type: TransactionType) {
        _transactionType.value = type
    }

    fun addTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.insertTransaction(transaction)
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun getCategoryExpenseTotals(startTime: Long, endTime: Long): Flow<List<CategoryTotal>> =
        repository.getCategoryExpenseTotals(startTime, endTime)

    fun getCategoryIncomeTotals(startTime: Long, endTime: Long): Flow<List<CategoryTotal>> =
        repository.getCategoryIncomeTotals(startTime, endTime)

    private fun sortTransactions(transactions: List<TransactionEntity>, sortType: SortType): List<TransactionEntity> {
        return when (sortType) {
            SortType.DATE_DESC -> transactions.sortedByDescending { it.timestamp }
            SortType.DATE_ASC -> transactions.sortedBy { it.timestamp }
            SortType.AMOUNT_DESC -> transactions.sortedByDescending { it.amount }
            SortType.AMOUNT_ASC -> transactions.sortedBy { it.amount }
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

enum class TransactionType {
    ALL, INCOME, EXPENSE
}
