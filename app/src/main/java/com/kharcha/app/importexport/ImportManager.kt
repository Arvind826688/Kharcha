package com.kharcha.app.importexport
import android.content.Context
import android.net.Uri
import com.kharcha.app.data.datastore.SettingsDataStore
import com.kharcha.app.data.model.CategoryEntity
import com.kharcha.app.data.model.RecurrenceType
import com.kharcha.app.data.model.TransactionEntity
import com.kharcha.app.data.model.TransactionType
import com.kharcha.app.data.repository.CategoryRepository
import com.kharcha.app.data.repository.TransactionRepository
import com.opencsv.CSVParserBuilder
import com.opencsv.CSVReaderBuilder
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.InputStreamReader
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class ImportManager @Inject constructor(
@ApplicationContext private val context: Context,
private val transactionRepository: TransactionRepository,
private val categoryRepository: CategoryRepository,
private val settingsDataStore: SettingsDataStore
) {
private val dateFormatters = listOf(
DateTimeFormatter.ISO_LOCAL_DATE_TIME,
DateTimeFormatter.ISO_LOCAL_DATE,
DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
DateTimeFormatter.ofPattern("yyyy-MM-dd"),
DateTimeFormatter.ofPattern("dd/MM/yyyy"),
DateTimeFormatter.ofPattern("MM/dd/yyyy"),
DateTimeFormatter.ofPattern("dd-MM-yyyy"),
DateTimeFormatter.ofPattern("MM-dd-yyyy")
)
suspend fun importFromCsv(uri: Uri) {
val defaultCurrency = settingsDataStore.currency.first()
context.contentResolver.openInputStream(uri)?.use { inputStream ->
val parser = CSVParserBuilder().withSeparator(',').build()
val reader = CSVReaderBuilder(InputStreamReader(inputStream))
.withCSVParser(parser)
.build()
val allRows = reader.readAll()
if (allRows.isEmpty()) return
val headers = allRows[^0].map { it.trim().lowercase() }
val dataRows = allRows.drop(1)
// Flexible header mapping
val typeIdx = headers.indexOfFirst { it.contains("type") }
val amountIdx = headers.indexOfFirst { it.contains("amount") }
val currencyIdx = headers.indexOfFirst { it.contains("currency") }
val dateIdx = headers.indexOfFirst { it.contains("date") }
val categoryIdx = headers.indexOfFirst { it.contains("category") }
val noteIdx = headers.indexOfFirst { it.contains("note") }
val recurringIdx = headers.indexOfFirst { it.contains("recurring") }
val recurrenceTypeIdx = headers.indexOfFirst { it.contains("recurrence") && i
val transactions = dataRows.mapNotNull { row ->
try {
val type = if (typeIdx >= 0) parseTransactionType(row[typeIdx].trim()
val amount = if (amountIdx >= 0) row[amountIdx].trim().toDoubleOrNull
val currency = if (currencyIdx >= 0) row[currencyIdx].trim().ifEmpty
val date = if (dateIdx >= 0) parseDate(row[dateIdx].trim()) else Loca
val categoryName = if (categoryIdx >= 0) row[categoryIdx].trim() else
val note = if (noteIdx >= 0) row[noteIdx].trim() else ""
val isRecurring = if (recurringIdx >= 0) row[recurringIdx].trim().toB
val recurrenceType = if (recurrenceTypeIdx >= 0 && isRecurring) {
parseRecurrenceType(row[recurrenceTypeIdx].trim())
} else null
// Find or create category
var category = categoryRepository.findByNameAndType(categoryName, typ
if (category == null) {
val newCategoryId = categoryRepository.insert(
CategoryEntity(name = categoryName, type = type)
)
category = categoryRepository.getById(newCategoryId)
}
TransactionEntity(
type = type,
amount = amount,
currency = currency,
date = date,
categoryId = category?.id ?: 1,
note = note,
isRecurring = isRecurring,
recurrenceType = recurrenceType
)
} catch (e: Exception) {
null
}
}
transactionRepository.insertAll(transactions)
}
}
suspend fun importFromXlsx(uri: Uri) {
val defaultCurrency = settingsDataStore.currency.first()
context.contentResolver.openInputStream(uri)?.use { inputStream ->
val workbook = WorkbookFactory.create(inputStream)
val sheet = workbook.getSheetAt(0)
if (sheet.physicalNumberOfRows == 0) return
val headerRow = sheet.getRow(0)
val headers = (0 until headerRow.lastCellNum).map {
headerRow.getCell(it)?.stringCellValue?.trim()?.lowercase() ?: ""
}
val typeIdx = headers.indexOfFirst { it.contains("type") }
val amountIdx = headers.indexOfFirst { it.contains("amount") }
val currencyIdx = headers.indexOfFirst { it.contains("currency") }
val dateIdx = headers.indexOfFirst { it.contains("date") }
val categoryIdx = headers.indexOfFirst { it.contains("category") }
val noteIdx = headers.indexOfFirst { it.contains("note") }
val recurringIdx = headers.indexOfFirst { it.contains("recurring") }
val recurrenceTypeIdx = headers.indexOfFirst { it.contains("recurrence") && i
val transactions = (1 until sheet.physicalNumberOfRows).mapNotNull { rowIdx -
try {
val row = sheet.getRow(rowIdx)
val type = if (typeIdx >= 0) parseTransactionType(row.getCell(typeIdx
val amount = if (amountIdx >= 0) row.getCell(amountIdx)?.numericCellV
val currency = if (currencyIdx >= 0) {
row.getCell(currencyIdx)?.stringCellValue?.trim()?.ifEmpty { defa
} else defaultCurrency
val date = if (dateIdx >= 0) {
parseDate(row.getCell(dateIdx)?.stringCellValue ?: "")
} else LocalDateTime.now()
val categoryName = if (categoryIdx >= 0) {
row.getCell(categoryIdx)?.stringCellValue?.trim() ?: "Uncategoriz
} else "Uncategorized"
val note = if (noteIdx >= 0) row.getCell(noteIdx)?.stringCellValue ?:
val isRecurring = if (recurringIdx >= 0) {
row.getCell(recurringIdx)?.booleanCellValue ?: false
} else false
val recurrenceType = if (recurrenceTypeIdx >= 0 && isRecurring) {
parseRecurrenceType(row.getCell(recurrenceTypeIdx)?.stringCellVal
} else null
var category = categoryRepository.findByNameAndType(categoryName, typ
if (category == null) {
val newCategoryId = categoryRepository.insert(
CategoryEntity(name = categoryName, type = type)
)
category = categoryRepository.getById(newCategoryId)
}
TransactionEntity(
type = type,
amount = amount,
currency = currency,
date = date,
categoryId = category?.id ?: 1,
note = note,
isRecurring = isRecurring,
recurrenceType = recurrenceType
)
} catch (e: Exception) {
null
}
}
transactionRepository.insertAll(transactions)
workbook.close()
}
}
suspend fun importFromJson(uri: Uri) {
context.contentResolver.openInputStream(uri)?.use { inputStream ->
val jsonString = inputStream.bufferedReader().use { it.readText() }
val backup = Json.decodeFromString<BackupData>(jsonString)
// Import categories first
backup.categories.forEach { serializableCategory ->
val existing = categoryRepository.findByNameAndType(
serializableCategory.name,
TransactionType.valueOf(serializableCategory.type)
)
if (existing == null) {
categoryRepository.insert(
CategoryEntity(
name = serializableCategory.name,
type = TransactionType.valueOf(serializableCategory.type),
icon = serializableCategory.icon,
color = serializableCategory.color,
isDefault = serializableCategory.isDefault
)
)
}
}
// Import transactions
val transactions = backup.transactions.map { serializable ->
TransactionEntity(
type = TransactionType.valueOf(serializable.type),
amount = serializable.amount,
currency = serializable.currency,
date = LocalDateTime.parse(serializable.date, DateTimeFormatter.ISO_L
categoryId = serializable.categoryId,
accountId = serializable.accountId,
note = serializable.note,
metadata = serializable.metadata,
isRecurring = serializable.isRecurring,
recurrenceType = serializable.recurrenceType?.let { RecurrenceType.va
lastProcessedDate = serializable.lastProcessedDate?.let { LocalDate.p
)
}
transactionRepository.insertAll(transactions)
}
}
private fun parseDate(dateString: String): LocalDateTime {
for (formatter in dateFormatters) {
try {
return try {
LocalDateTime.parse(dateString, formatter)
} catch (e: DateTimeParseException) {
LocalDate.parse(dateString, formatter).atStartOfDay()
}
} catch (e: DateTimeParseException) {
continue
}
}
return LocalDateTime.now()
}
private fun parseTransactionType(value: String): TransactionType {
return when (value.uppercase()) {
"INCOME", "IN" -> TransactionType.INCOME
"TRANSFER", "TRANS" -> TransactionType.TRANSFER
else -> TransactionType.EXPENSE
}
}
private fun parseRecurrenceType(value: String): RecurrenceType? {
return when (value.uppercase()) {
"DAILY" -> RecurrenceType.DAILY
"WEEKLY" -> RecurrenceType.WEEKLY
"MONTHLY" -> RecurrenceType.MONTHLY
"YEARLY" -> RecurrenceType.YEARLY
else -> null
}
}
}
