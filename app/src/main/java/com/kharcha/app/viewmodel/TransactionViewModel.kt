package com.kharcha.app.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kharcha.app.data.model.TransactionEntity
import com.kharcha.app.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class TransactionViewModel @Inject constructor(
private val repository: TransactionRepository
) : ViewModel() {
private val _searchQuery = MutableStateFlow("")
val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
val allTransactions: StateFlow<List<TransactionEntity>> = _searchQuery
.flatMapLatest { query ->
if (query.isEmpty()) {
repository.getAllTransactions()
} else {
repository.searchTransactions(query)
}
}
.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
fun setSearchQuery(query: String) {
_searchQuery.value = query
}
fun insertTransaction(transaction: TransactionEntity) {
viewModelScope.launch {
repository.insert(transaction)
}
}
fun updateTransaction(transaction: TransactionEntity) {
viewModelScope.launch {
repository.update(transaction)
}
}
fun deleteTransaction(transaction: TransactionEntity) {
viewModelScope.launch {
repository.delete(transaction)
}
}
suspend fun getTransactionById(id: Long): TransactionEntity? {
return repository.getById(id)
}
}