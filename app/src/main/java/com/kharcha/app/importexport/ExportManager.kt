package com.kharcha.app.importexport
import android.content.Context
import android.net.Uri
import com.kharcha.app.data.model.CategoryEntity
import com.kharcha.app.data.model.TransactionEntity
import com.kharcha.app.data.repository.CategoryRepository
import com.kharcha.app.data.repository.TransactionRepository
import com.opencsv.CSVWriter
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.OutputStreamWriter
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class ExportManager @Inject constructor(
@ApplicationContext private val context: Context,
private val transactionRepository: TransactionRepository,
private val categoryRepository: CategoryRepository
) {
suspend fun exportToCsv(uri: Uri) {
val transactions = transactionRepository.getAllTransactions().first()
context.contentResolver.openOutputStream(uri)?.use { outputStream ->
val writer = CSVWriter(OutputStreamWriter(outputStream))
// Write header
writer.writeNext(arrayOf(
"ID", "Type", "Amount", "Currency", "Date", "Category",
"Account", "Note", "IsRecurring", "RecurrenceType"
))
// Write data
transactions.forEach { transaction ->
writer.writeNext(arrayOf(
transaction.id.toString(),
transaction.type.name,
transaction.amount.toString(),
transaction.currency,
transaction.date.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
transaction.categoryId.toString(),
transaction.accountId?.toString() ?: "",
transaction.note,
transaction.isRecurring.toString(),
transaction.recurrenceType?.name ?: ""
))
}
writer.close()
}
}
suspend fun exportToJson(uri: Uri) {
val transactions = transactionRepository.getAllTransactions().first()
val categories = categoryRepository.getAllCategories().first()
val backup = BackupData(
transactions = transactions.map { it.toSerializable() },
categories = categories.map { it.toSerializable() }
)
val json = Json { prettyPrint = true }
val jsonString = json.encodeToString(backup)
context.contentResolver.openOutputStream(uri)?.use { outputStream ->
outputStream.write(jsonString.toByteArray())
}
}
suspend fun exportToXlsx(uri: Uri) {
val transactions = transactionRepository.getAllTransactions().first()
val categories = categoryRepository.getAllCategories().first()
val workbook = XSSFWorkbook()
// Transactions sheet
val transactionSheet = workbook.createSheet("Transactions")
val transHeaderRow = transactionSheet.createRow(0)
val transHeaders = listOf("ID", "Type", "Amount", "Currency", "Date", "Category",
transHeaders.forEachIndexed { index, header ->
transHeaderRow.createCell(index).setCellValue(header)
}
transactions.forEachIndexed { index, transaction ->
val row = transactionSheet.createRow(index + 1)
row.createCell(0).setCellValue(transaction.id.toDouble())
row.createCell(1).setCellValue(transaction.type.name)
row.createCell(2).setCellValue(transaction.amount)
row.createCell(3).setCellValue(transaction.currency)
row.createCell(4).setCellValue(transaction.date.format(DateTimeFormatter.ISO_
row.createCell(5).setCellValue(transaction.categoryId.toDouble())
row.createCell(6).setCellValue(transaction.accountId?.toDouble() ?: 0.0)
row.createCell(7).setCellValue(transaction.note)
row.createCell(8).setCellValue(transaction.isRecurring)
row.createCell(9).setCellValue(transaction.recurrenceType?.name ?: "")
}
// Categories sheet
val categorySheet = workbook.createSheet("Categories")
val catHeaderRow = categorySheet.createRow(0)
val catHeaders = listOf("ID", "Name", "Type", "IsDefault")
catHeaders.forEachIndexed { index, header ->
catHeaderRow.createCell(index).setCellValue(header)
}
categories.forEachIndexed { index, category ->
val row = categorySheet.createRow(index + 1)
row.createCell(0).setCellValue(category.id.toDouble())
row.createCell(1).setCellValue(category.name)
row.createCell(2).setCellValue(category.type.name)
row.createCell(3).setCellValue(category.isDefault)
}
context.contentResolver.openOutputStream(uri)?.use { outputStream ->
workbook.write(outputStream)
workbook.close()
}
}
}
@Serializable
data class BackupData(
val transactions: List<SerializableTransaction>,
val categories: List<SerializableCategory>
)
@Serializable
data class SerializableTransaction(
val id: Long,
val type: String,
val amount: Double,
val currency: String,
val date: String,
val categoryId: Long,
val accountId: Long?,
val note: String,
val metadata: String,
val isRecurring: Boolean,
val recurrenceType: String?,
val lastProcessedDate: String?
)
@Serializable
data class SerializableCategory(
val id: Long,
val name: String,
val type: String,
val icon: String?,
val color: String?,
val isDefault: Boolean
)
private fun TransactionEntity.toSerializable() = SerializableTransaction(
id = id,
type = type.name,
amount = amount,
currency = currency,
date = date.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
categoryId = categoryId,
accountId = accountId,
note = note,
metadata = metadata,
isRecurring = isRecurring,
recurrenceType = recurrenceType?.name,
lastProcessedDate = lastProcessedDate?.format(DateTimeFormatter.ISO_DATE)
)
private fun CategoryEntity.toSerializable() = SerializableCategory(
id = id,
name = name,
type = type.name,
icon = icon,
color = color,
isDefault = isDefault
)
