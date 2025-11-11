package com.kharcha.app.data.repository
import com.kharcha.app.data.dao.TransactionDao
import com.kharcha.app.data.model.TransactionEntity
import com.kharcha.app.data.model.TransactionType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class TransactionRepository @Inject constructor(
private val transactionDao: TransactionDao
) {
fun getAllTransactions(): Flow<List<TransactionEntity>> =
transactionDao.getAllTransactions()
fun getTransactionsByType(type: TransactionType): Flow<List<TransactionEntity>> =
transactionDao.getTransactionsByType(type)
fun getTransactionsByDateRange(
startDate: LocalDateTime,
endDate: LocalDateTime
): Flow<List<TransactionEntity>> =
transactionDao.getTransactionsByDateRange(startDate, endDate)
fun getTransactionsByCategory(categoryId: Long): Flow<List<TransactionEntity>> =
transactionDao.getTransactionsByCategory(categoryId)
suspend fun getRecurringTransactions(): List<TransactionEntity> =
transactionDao.getRecurringTransactions()
fun getTotalByType(
type: TransactionType,
startDate: LocalDateTime,
endDate: LocalDateTime
): Flow<Double?> =
transactionDao.getTotalByType(type, startDate, endDate)
fun searchTransactions(query: String): Flow<List<TransactionEntity>> =
transactionDao.searchTransactions(query)
suspend fun insert(transaction: TransactionEntity): Long =
transactionDao.insert(transaction)
suspend fun insertAll(transactions: List<TransactionEntity>) =
transactionDao.insertAll(transactions)
suspend fun update(transaction: TransactionEntity) =
transactionDao.update(transaction)
suspend fun delete(transaction: TransactionEntity) =
transactionDao.delete(transaction)
suspend fun deleteAll() =
transactionDao.deleteAll()
suspend fun getById(id: Long): TransactionEntity? =
transactionDao.getById(id)
}