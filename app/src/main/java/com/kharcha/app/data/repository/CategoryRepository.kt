package com.kharcha.app.data.repository
import com.kharcha.app.data.dao.CategoryDao
import com.kharcha.app.data.model.CategoryEntity
import com.kharcha.app.data.model.TransactionType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class CategoryRepository @Inject constructor(
private val categoryDao: CategoryDao
) {
fun getAllCategories(): Flow<List<CategoryEntity>> =
categoryDao.getAllCategories()
fun getCategoriesByType(type: TransactionType): Flow<List<CategoryEntity>> =
categoryDao.getCategoriesByType(type)
suspend fun findByNameAndType(name: String, type: TransactionType): CategoryEntity? =
categoryDao.findByNameAndType(name, type)
suspend fun insert(category: CategoryEntity): Long =
categoryDao.insert(category)
suspend fun insertAll(categories: List<CategoryEntity>) =
categoryDao.insertAll(categories)
suspend fun update(category: CategoryEntity) =
categoryDao.update(category)
suspend fun delete(category: CategoryEntity) =
categoryDao.delete(category)
suspend fun getById(id: Long): CategoryEntity? =
categoryDao.getById(id)
}