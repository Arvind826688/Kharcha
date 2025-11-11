package com.example.kharcha.viewmodel

import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.model.CategoryTotal
import com.example.kharcha.data.model.TransactionEntity
import com.example.kharcha.repository.TransactionRepository
import com.example.kharcha.utils.ExportImportUtils
import com.example.kharcha.widget.BalanceWidgetProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val repository: TransactionRepository,
    private val application: Application,
    private val exportImportUtils: ExportImportUtils
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _sortType = MutableStateFlow(SortType.DATE_DESC)
    val sortType: StateFlow<SortType> = _sortType

    val allTransactions: StateFlow<List<TransactionEntity>> =
        combine(searchQuery, sortType) { query, sort ->
            repository.getAllTransactions()
                .flatMapLatest { transactions ->
                    val filteredList = if (query.isBlank()) {
                        transactions
                    } else {
                        transactions.filter {
                            it.note.contains(query, ignoreCase = true) ||
                                    it.category.contains(query, ignoreCase = true)
                        }
                    }
                    val sortedList = when (sort) {
                        SortType.DATE_DESC -> filteredList.sortedByDescending { it.timestamp }
                        SortType.DATE_ASC -> filteredList.sortedBy { it.timestamp }
                        SortType.AMOUNT_DESC -> filteredList.sortedByDescending { it.amount }
                        SortType.AMOUNT_ASC -> filteredList.sortedBy { it.amount }
                    }
                    MutableStateFlow(sortedList)
                }
        }.flatMapLatest { it }
            .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), emptyList())


    val totalIncome: StateFlow<Double> = repository.getTotalIncomesByDateRange(0, Long.MAX_VALUE)
        .combine(_searchQuery) { income, query ->
            if (query.isBlank()) {
                income ?: 0.0
            } else {
                allTransactions.value.filter { it.transactionType == "INCOME" }.sumOf { it.amount }
            }
        }.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), 0.0)


    val totalExpense: StateFlow<Double> = repository.getTotalExpensesByDateRange(0, Long.MAX_VALUE)
        .combine(_searchQuery) { expense, query ->
            if (query.isBlank()) {
                expense ?: 0.0
            } else {
                allTransactions.value.filter { it.transactionType == "EXPENSE" }.sumOf { it.amount }
            }
        }.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), 0.0)

    fun getCategoryIncomeTotals(startTime: Long, endTime: Long): Flow<List<CategoryTotal>> {
        return repository.getCategoryIncomeTotals(startTime, endTime)
    }

    fun getCategoryExpenseTotals(startTime: Long, endTime: Long): Flow<List<CategoryTotal>> {
        return repository.getCategoryExpenseTotals(startTime, endTime)
    }


    fun insertTransaction(transaction: TransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertTransaction(transaction)
            updateWidget()
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTransaction(transaction)
            updateWidget()
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTransaction(transaction)
            updateWidget()
        }
    }

    private fun updateWidget() {
        val intent = Intent(application, BalanceWidgetProvider::class.java)
        intent.action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
        val ids = AppWidgetManager.getInstance(application).getAppWidgetIds(ComponentName(application, BalanceWidgetProvider::class.java))
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        application.sendBroadcast(intent)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortType(sortType: SortType) {
        _sortType.value = sortType
    }

    fun importFromCsv(uri: Uri) {
        viewModelScope.launch {
            exportImportUtils.import(uri)
        }
    }

    fun exportToCsv(uri: Uri) {
        viewModelScope.launch {
            exportImportUtils.export(uri, "csv")
        }
    }
}