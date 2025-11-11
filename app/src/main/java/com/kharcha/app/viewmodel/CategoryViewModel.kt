package com.kharcha.app.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kharcha.app.data.model.CategoryEntity
import com.kharcha.app.data.model.TransactionType
import com.kharcha.app.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class CategoryViewModel @Inject constructor(
private val repository: CategoryRepository
) : ViewModel() {
val categories: StateFlow<List<CategoryEntity>> = repository.getAllCategories()
.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
init {
viewModelScope.launch {
initializeDefaultCategories()
}
}
private suspend fun initializeDefaultCategories() {
val expenseCategories = listOf("Food", "Transport", "Shopping", "Entertainment",
val incomeCategories = listOf("Salary", "Business", "Investment", "Gift")
expenseCategories.forEach { name ->
if (repository.findByNameAndType(name, TransactionType.EXPENSE) == null) {
repository.insert(CategoryEntity(name = name, type = TransactionType.EXPE
}
}
incomeCategories.forEach { name ->
if (repository.findByNameAndType(name, TransactionType.INCOME) == null) {
repository.insert(CategoryEntity(name = name, type = TransactionType.INCO
}
}
}
suspend fun addCategory(name: String, type: TransactionType) {
repository.insert(CategoryEntity(name = name, type = type))
}
suspend fun deleteCategory(category: CategoryEntity) {
repository.delete(category)
}
}
