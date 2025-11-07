package com.example.kharcha.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.model.CategoryEntity
import com.example.kharcha.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for managing category data.
 */
@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val repository: CategoryRepository
) : ViewModel() {

    val categories = repository.getAllCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Initialize default categories if database is empty
        viewModelScope.launch {
            if (categories.value.isEmpty()) {
                initializeDefaultCategories()
            }
        }
    }

    private suspend fun initializeDefaultCategories() {
        val defaultCategories = listOf(
            CategoryEntity(name = "Food & Dining", isDefault = true),
            CategoryEntity(name = "Transport", isDefault = true),
            CategoryEntity(name = "Shopping", isDefault = true),
            CategoryEntity(name = "Entertainment", isDefault = true),
            CategoryEntity(name = "Bills & Utilities", isDefault = true),
            CategoryEntity(name = "Health", isDefault = true),
            CategoryEntity(name = "Education", isDefault = true),
            CategoryEntity(name = "Others", isDefault = true)
        )
        repository.insertCategories(defaultCategories)
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            val existing = repository.getCategoryByName(name)
            if (existing == null) {
                repository.insertCategory(CategoryEntity(name = name, isDefault = false))
            }
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            if (!category.isDefault) {
                repository.deleteCategory(category)
            }
        }
    }
}
