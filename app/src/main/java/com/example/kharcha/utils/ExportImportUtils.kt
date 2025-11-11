package com.example.kharcha.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.kharcha.data.db.KharchaDatabase
import com.example.kharcha.data.model.CategoryEntity
import com.example.kharcha.data.model.ExpenseEntity
import com.example.kharcha.data.model.TransactionEntity
import com.opencsv.CSVReaderBuilder
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility for exporting and importing transaction data.
 */
@Singleton
class ExportImportUtils @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: KharchaDatabase
) {

    private suspend fun exportToCSV(uri: Uri) {
        withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { output ->
                val header = "ID,Amount,Category,Note,Timestamp,Currency,IsRecurring,RecurrenceType,TransactionDetails,UpiRefNo,OrderId,Remarks,Account\n"
                output.write(header.toByteArray())
                val expenses = database.expenseDao().getAllExpenses().first()
                expenses.forEach { expense ->
                    val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(expense.timestamp))
                    val line = listOf(
                        expense.id,
                        expense.amount,
                        expense.category,
                        expense.note,
                        timestamp,
                        expense.currency,
                        expense.isRecurring,
                        expense.recurrenceType ?: "",
                        expense.transactionDetails ?: "",
                        expense.upiRefNo ?: "",
                        expense.orderId ?: "",
                        expense.remarks ?: "",
                        expense.account ?: ""
                    ).joinToString(separator = ",") { "\"$it\"" } + "\n"
                    output.write(line.toByteArray())
                }
            }
        }
    }

    private suspend fun exportToJSON(uri: Uri) {
        withContext(Dispatchers.IO) {
            val jsonObject = JSONObject()
            val transactionsArray = JSONArray()
            val categoriesArray = JSONArray()

            database.transactionDao().getAllTransactions().first().forEach { transaction ->
                val transactionJson = JSONObject().apply {
                    put("id", transaction.id)
                    put("amount", transaction.amount)
                    put("category", transaction.category)
                    put("note", transaction.note)
                    put("timestamp", transaction.timestamp)
                    put("currency", transaction.currency)
                    put("isRecurring", transaction.isRecurring)
                    put("recurrenceType", transaction.recurrenceType)
                    put("transactionType", transaction.transactionType)
                }
                transactionsArray.put(transactionJson)
            }

            database.categoryDao().getAllCategories().first().forEach { category ->
                val categoryJson = JSONObject().apply {
                    put("name", category.name)
                    put("isDefault", category.isDefault)
                }
                categoriesArray.put(categoryJson)
            }

            jsonObject.put("transactions", transactionsArray)
            jsonObject.put("categories", categoriesArray)
            jsonObject.put("exportDate", System.currentTimeMillis())


            context.contentResolver.openOutputStream(uri)?.use { output ->
                output.write(jsonObject.toString(2).toByteArray())
            }
        }
    }

    private suspend fun importFromJSON(jsonString: String) {
        val jsonObject = JSONObject(jsonString)
        val transactionsArray = jsonObject.getJSONArray("transactions")
        val categoriesArray = jsonObject.optJSONArray("categories")

        val transactions = mutableListOf<TransactionEntity>()
        for (i in 0 until transactionsArray.length()) {
            val transactionJson = transactionsArray.getJSONObject(i)
            transactions.add(
                TransactionEntity(
                    id = transactionJson.optLong("id", 0),
                    amount = transactionJson.getDouble("amount"),
                    category = transactionJson.getString("category"),
                    note = transactionJson.optString("note", ""),
                    timestamp = transactionJson.getLong("timestamp"),
                    currency = transactionJson.optString("currency", "₹"),
                    isRecurring = transactionJson.optBoolean("isRecurring", false),
                    recurrenceType = transactionJson.optString("recurrenceType"),
                    transactionType = transactionJson.getString("transactionType")
                )
            )
        }
        database.transactionDao().insertTransactions(transactions)

        categoriesArray?.let { catArray ->
            val categories = mutableListOf<CategoryEntity>()
            for (i in 0 until catArray.length()) {
                val catJson = catArray.getJSONObject(i)
                categories.add(
                    CategoryEntity(
                        name = catJson.getString("name"),
                        isDefault = catJson.optBoolean("isDefault", false)
                    )
                )
            }
            database.categoryDao().insertCategories(categories)
        }
    }

    private fun parseTimestamp(date: String, time: String): Long {
        val supportedFormats = listOf(
            "dd/MM/yyyy HH:mm:ss",
            "d/M/yyyy H:mm:ss",
            "dd/MM/yy HH:mm:ss",
            "d/M/yy H:mm:ss",
            "MM/dd/yyyy HH:mm:ss",
            "M/d/yyyy H:mm:ss",
            "MM/dd/yy HH:mm:ss",
            "M/d/yy H:mm:ss",
            "yyyy-MM-dd HH:mm:ss"
        )
        val dateTimeString = "$date $time"
        for (format in supportedFormats) {
            try {
                return SimpleDateFormat(format, Locale.getDefault()).parse(dateTimeString)?.time ?: continue
            } catch (e: Exception) {
                // continue to next format
            }
        }
        Log.w("ImportUtils", "Could not parse date-time: $dateTimeString")
        return 0L
    }

    private suspend fun importFromCSV(uri: Uri) {
        withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                try {
                    val reader = CSVReaderBuilder(InputStreamReader(inputStream)).withSkipLines(1).build()
                    val lines = reader.readAll()
                    Log.i("ImportUtils", "Starting CSV import. Found ${lines.size} rows.")

                    val expenses = lines.mapNotNull { line ->
                        try {
                            if (line.size < 11) {
                                Log.w("ImportUtils", "Skipping malformed CSV line: ${line.joinToString(",")}")
                                return@mapNotNull null
                            }

                            val date = line[0]
                            val time = line[1]
                            val transactionDetails = line[2]
                            val account = line[4]
                            val amount = line[5].replace(",", "").toDoubleOrNull()
                            val upiRefNo = line[6]
                            val orderId = line[7]
                            val remarks = line[8]
                            val category = line[9].replace("#", "").trim()
                            val note = line[10]

                            if (date.isBlank() || time.isBlank()) {
                                Log.w("ImportUtils", "Skipping row due to blank date/time: ${line.joinToString(",")}")
                                return@mapNotNull null
                            }
                             if (amount == null) {
                                Log.w("ImportUtils", "Skipping row due to unparseable amount: ${line.joinToString(",")}")
                                return@mapNotNull null
                            }

                            val timestamp = parseTimestamp(date, time)
                            if (timestamp == 0L) {
                                return@mapNotNull null
                            }

                            ExpenseEntity(
                                amount = amount,
                                category = category,
                                note = note,
                                timestamp = timestamp,
                                currency = "₹", // Assuming INR
                                isRecurring = false,
                                transactionDetails = transactionDetails,
                                account = account,
                                upiRefNo = upiRefNo,
                                orderId = orderId,
                                remarks = remarks
                            )
                        } catch (e: Exception) {
                            Log.e("ImportUtils", "Failed to parse CSV line: ${line.joinToString(",")}", e)
                            null // Skip lines that can't be parsed
                        }
                    }

                    if (expenses.isNotEmpty()) {
                        database.expenseDao().insertExpenses(expenses)
                        Log.i("ImportUtils", "Successfully imported ${expenses.size} expenses from CSV.")
                    } else {
                        Log.w("ImportUtils", "Import finished, but no valid expenses were found in the CSV file.")
                    }

                } catch (e: Exception) {
                    Log.e("ImportUtils", "Failed to import CSV file", e)
                }
            }
        }
    }

    private suspend fun importFromXLSX(uri: Uri) {
        withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                try {
                    val workbook = WorkbookFactory.create(inputStream)
                    val sheet = workbook.getSheetAt(0)
                    val formatter = DataFormatter()
                    val rowCount = sheet.physicalNumberOfRows

                    Log.i("ImportUtils", "Starting XLSX import. Found $rowCount rows.")

                    val expenses = sheet.drop(1).mapNotNull { row ->
                        try {
                            val date = formatter.formatCellValue(row.getCell(0))
                            val time = formatter.formatCellValue(row.getCell(1))
                            val transactionDetails = formatter.formatCellValue(row.getCell(2))
                            val account = formatter.formatCellValue(row.getCell(4))
                            val amountString = formatter.formatCellValue(row.getCell(5))
                            val amount = amountString.replace(",", "").toDoubleOrNull()
                            val upiRefNo = formatter.formatCellValue(row.getCell(6))
                            val orderId = formatter.formatCellValue(row.getCell(7))
                            val remarks = formatter.formatCellValue(row.getCell(8))
                            val category = formatter.formatCellValue(row.getCell(9)).replace("#", "").trim()
                            val note = formatter.formatCellValue(row.getCell(10))

                           if (date.isBlank() || time.isBlank()) {
                                Log.w("ImportUtils", "Skipping row ${row.rowNum} due to blank date/time.")
                                return@mapNotNull null
                            }
                             if (amount == null) {
                                Log.w("ImportUtils", "Skipping row ${row.rowNum} due to unparseable amount.")
                                return@mapNotNull null
                            }

                            val timestamp = parseTimestamp(date, time)
                            if (timestamp == 0L) {
                                 Log.w("ImportUtils", "Skipping row ${row.rowNum} due to unparseable date/time.")
                                return@mapNotNull null
                            }

                            ExpenseEntity(
                                amount = amount,
                                category = category,
                                note = note,
                                timestamp = timestamp,
                                currency = "₹", // Assuming INR
                                isRecurring = false,
                                transactionDetails = transactionDetails,
                                account = account,
                                upiRefNo = upiRefNo,
                                orderId = orderId,
                                remarks = remarks
                            )
                        } catch (e: Exception) {
                            Log.e("ImportUtils", "Failed to parse XLSX row: ${row.rowNum}", e)
                            null // Skip rows that can't be parsed
                        }
                    }

                    if (expenses.isNotEmpty()) {
                        database.expenseDao().insertExpenses(expenses)
                        Log.i("ImportUtils", "Successfully imported ${expenses.size} expenses from XLSX.")
                    } else {
                        Log.w("ImportUtils", "Import finished, but no valid expenses were found in the XLSX file.")
                    }

                } catch (e: Exception) {
                    Log.e("ImportUtils", "Failed to import XLSX file", e)
                }
            }
        }
    }

    suspend fun export(uri: Uri, format: String) {
        when (format) {
            "csv" -> exportToCSV(uri)
            "json" -> exportToJSON(uri)
        }
    }

    suspend fun import(uri: Uri) {
        withContext(Dispatchers.IO) {
            val extension = context.contentResolver.getType(uri)?.split("/")?.last()
            when (extension) {
                "csv", "comma-separated-values" -> importFromCSV(uri)
                "vnd.openxmlformats-officedocument.spreadsheetml.sheet" -> importFromXLSX(uri)
                "json" -> {
                    val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    content?.let { importFromJSON(it) }
                }
                else -> {
                    Log.w("ImportUtils", "Unsupported file type: $extension")
                }
            }
        }
    }
}
