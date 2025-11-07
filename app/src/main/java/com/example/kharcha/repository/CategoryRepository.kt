package com.example.kharcha.repository

import com.example.kharcha.data.dao.CategoryDao
import com.example.kharcha.data.model.CategoryEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for category data operations.
 */
@Singleton
class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao
) {

    fun getAllCategories(): Flow<List<CategoryEntity>> = categoryDao.getAllCategories()

    suspend fun insertCategory(category: CategoryEntity) = categoryDao.insertCategory(category)

    suspend fun insertCategories(categories: List<CategoryEntity>) =
        categoryDao.insertCategories(categories)

    suspend fun deleteCategory(category: CategoryEntity) = categoryDao.deleteCategory(category)

    suspend fun getCategoryByName(name: String): CategoryEntity? =
        categoryDao.getCategoryByName(name)
}
