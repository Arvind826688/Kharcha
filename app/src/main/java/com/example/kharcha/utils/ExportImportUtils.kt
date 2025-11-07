package com.example.kharcha.utils

import android.content.Context
import android.net.Uri
import com.example.kharcha.data.db.KharchaDatabase
import com.example.kharcha.data.model.CategoryEntity
import com.example.kharcha.data.model.TransactionEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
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
                output.write("ID,Amount,Category,Note,Timestamp,Currency,IsRecurring,RecurrenceType,TransactionType\n".toByteArray())
                val transactions = database.transactionDao().getAllTransactions().first()
                transactions.forEach { transaction ->
                    val line = "${transaction.id},${transaction.amount},${transaction.category},${transaction.note},${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(transaction.timestamp))},${transaction.currency},${transaction.isRecurring},${transaction.recurrenceType ?: ""},${transaction.transactionType}\n"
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

    private suspend fun importFromCSV(csvString: String) {
        val lines = csvString.lines()
        // Skip header
        lines.drop(1).forEach { line ->
            if (line.isNotBlank()) {
                try {
                    val parts = line.split(",")
                    val transaction = TransactionEntity(
                        id = parts[0].toLong(),
                        amount = parts[1].toDouble(),
                        category = parts[2],
                        note = parts[3],
                        timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(parts[4])?.time ?: System.currentTimeMillis(),
                        currency = parts[5],
                        isRecurring = parts[6].toBoolean(),
                        recurrenceType = parts[7].ifEmpty { null },
                        transactionType = parts[8]
                    )
                    database.transactionDao().insertTransaction(transaction)
                } catch (e: Exception) {
                    // Handle parsing error for a line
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
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            content?.let {
                if (it.trim().startsWith("{")) {
                    importFromJSON(it)
                } else {
                    importFromCSV(it)
                }
            }
        }
    }
}
