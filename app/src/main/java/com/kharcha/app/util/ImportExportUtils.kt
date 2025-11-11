package com.kharcha.app.util

import android.content.Context
import android.net.Uri
import com.kharcha.app.data.entity.CategoryEntity
import com.kharcha.app.data.entity.TransactionEntity
import com.kharcha.app.data.entity.TransactionType
import com.kharcha.app.data.repository.CategoryRepository
import com.kharcha.app.data.repository.TransactionRepository
import com.opencsv.CSVReader
import com.opencsv.CSVWriter
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.nio.charset.Charset
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

class ImportExportUtils @Inject constructor(
    @ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) {

    @Serializable
    data class ExportData(
        val transactions: List<TransactionExport>,
        val categories: List<CategoryExport>
    )

    @Serializable
    data class TransactionExport(
        val type: String,
        val amount: Double,
        val currency: String,
        val date: Long,
        val categoryName: String,
        val note: String,
        val metadata: String
    )

    @Serializable
    data class CategoryExport(
        val name: String,
        val type: String
    )

    suspend fun exportToJson(uri: Uri, transactions: List<TransactionEntity>, categories: List<CategoryEntity>) {
        val transactionsExport = transactions.map { tx ->
            val category = categoryRepository.getCategoryById(tx.categoryId)
            TransactionExport(
                type = tx.type.name,
                amount = tx.amount,
                currency = tx.currency,
                date = tx.date,
                categoryName = category?.name ?: "Unknown",
                note = tx.note,
                metadata = tx.metadata
            )
        }

        val categoriesExport = categories.map { cat ->
            CategoryExport(name = cat.name, type = cat.type.name)
        }

        val exportData = ExportData(transactionsExport, categoriesExport)
        val json = Json { prettyPrint = true }

        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(json.encodeToString(exportData).toByteArray())
        }
    }

    suspend fun exportToCsv(uri: Uri, transactions: List<TransactionEntity>) {
        context.contentResolver.openOutputStream(uri)?.use { output ->
            val writer = CSVWriter(OutputStreamWriter(output))
            writer.writeNext(arrayOf("Date", "Type", "Amount", "Currency", "Category", "Note"))

            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

            for (tx in transactions) {
                val category = categoryRepository.getCategoryById(tx.categoryId)
                writer.writeNext(
                    arrayOf(
                        dateFormat.format(Date(tx.date)),
                        tx.type.name,
                        tx.amount.toString(),
                        tx.currency,
                        category?.name ?: "Unknown",
                        tx.note
                    )
                )
            }
            writer.close()
        }
    }

    suspend fun exportToXlsx(uri: Uri, transactions: List<TransactionEntity>, categories: List<CategoryEntity>) {
        context.contentResolver.openOutputStream(uri)?.use { output ->
            val workbook = XSSFWorkbook()
            val transactionSheet = workbook.createSheet("Transactions")
            val categorySheet = workbook.createSheet("Categories")

            // Transaction sheet header
            val txHeaderRow = transactionSheet.createRow(0)
            txHeaderRow.createCell(0).setCellValue("Date")
            txHeaderRow.createCell(1).setCellValue("Type")
            txHeaderRow.createCell(2).setCellValue("Amount")
            txHeaderRow.createCell(3).setCellValue("Currency")
            txHeaderRow.createCell(4).setCellValue("Category")
            txHeaderRow.createCell(5).setCellValue("Note")

            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

            transactions.forEachIndexed { index, tx ->
                val row = transactionSheet.createRow(index + 1)
                val category = categoryRepository.getCategoryById(tx.categoryId)
                row.createCell(0).setCellValue(dateFormat.format(Date(tx.date)))
                row.createCell(1).setCellValue(tx.type.name)
                row.createCell(2).setCellValue(tx.amount)
                row.createCell(3).setCellValue(tx.currency)
                row.createCell(4).setCellValue(category?.name ?: "Unknown")
                row.createCell(5).setCellValue(tx.note)
            }

            // Category sheet header
            val catHeaderRow = categorySheet.createRow(0)
            catHeaderRow.createCell(0).setCellValue("Name")
            catHeaderRow.createCell(1).setCellValue("Type")

            categories.forEachIndexed { index, cat ->
                val row = categorySheet.createRow(index + 1)
                row.createCell(0).setCellValue(cat.name)
                row.createCell(1).setCellValue(cat.type.name)
            }

            workbook.write(output)
            workbook.close()
        }
    }

    suspend fun importFromJson(uri: Uri, defaultCurrency: String) {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val jsonString = input.readBytes().toString(Charsets.UTF_8)
            val json = Json { ignoreUnknownKeys = true }
            val exportData = json.decodeFromString<ExportData>(jsonString)

            // Import categories with deduplication
            for (catExport in exportData.categories) {
                val type = TransactionType.valueOf(catExport.type)
                val existing = categoryRepository.getCategoryByNameAndType(catExport.name, type)
                if (existing == null) {
                    categoryRepository.insert(
                        CategoryEntity(name = catExport.name, type = type)
                    )
                }
            }

            // Import transactions
            val transactions = exportData.transactions.mapNotNull { txExport ->
                val type = TransactionType.valueOf(txExport.type)
                val category = categoryRepository.getCategoryByNameAndType(txExport.categoryName, type)
                if (category != null) {
                    TransactionEntity(
                        type = type,
                        amount = txExport.amount,
                        currency = txExport.currency.ifEmpty { defaultCurrency },
                        date = txExport.date,
                        categoryId = category.id,
                        note = txExport.note,
                        metadata = txExport.metadata
                    )
                } else null
            }

            transactionRepository.insertAll(transactions)
        }
    }

    suspend fun importFromCsv(uri: Uri, defaultCurrency: String) {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val reader = CSVReader(InputStreamReader(input))
            val lines = reader.readAll()

            if (lines.isEmpty()) return

            val header = lines[0].map { it.trim().lowercase() }
            val dateIndex = header.indexOfFirst { it.contains("date") || it.contains("time") }
            val typeIndex = header.indexOfFirst { it.contains("type") }
            val amountIndex = header.indexOfFirst { it.contains("amount") }
            val currencyIndex = header.indexOfFirst { it.contains("currency") }
            val categoryIndex = header.indexOfFirst { it.contains("category") }
            val noteIndex = header.indexOfFirst { it.contains("note") }

            val transactions = mutableListOf<TransactionEntity>()

            for (i in 1 until lines.size) {
                val row = lines[i]
                try {
                    val dateStr = if (dateIndex >= 0 && dateIndex < row.size) row[dateIndex].trim() else ""
                    val date = parseDateFlexible(dateStr)

                    val typeStr = if (typeIndex >= 0 && typeIndex < row.size) row[typeIndex].trim() else "EXPENSE"
                    val type = try {
                        TransactionType.valueOf(typeStr.uppercase())
                    } catch (e: Exception) {
                        TransactionType.EXPENSE
                    }

                    val amountStr = if (amountIndex >= 0 && amountIndex < row.size) row[amountIndex].trim() else "0"
                    val amount = amountStr.replace(",", "").toDoubleOrNull() ?: 0.0

                    val currency = if (currencyIndex >= 0 && currencyIndex < row.size && row[currencyIndex].isNotBlank()) {
                        row[currencyIndex].trim()
                    } else {
                        defaultCurrency
                    }

                    val categoryName = if (categoryIndex >= 0 && categoryIndex < row.size) row[categoryIndex].trim() else "Others"
                    
                    var category = categoryRepository.getCategoryByNameAndType(categoryName, type)
                    if (category == null) {
                        val id = categoryRepository.insert(CategoryEntity(name = categoryName, type = type))
                        category = categoryRepository.getCategoryById(id)
                    }

                    val note = if (noteIndex >= 0 && noteIndex < row.size) row[noteIndex].trim() else ""

                    if (category != null && amount > 0) {
                        transactions.add(
                            TransactionEntity(
                                type = type,
                                amount = amount,
                                currency = currency,
                                date = date,
                                categoryId = category.id,
                                note = note
                            )
                        )
                    }
                } catch (e: Exception) {
                    // Skip malformed rows
                    continue
                }
            }

            transactionRepository.insertAll(transactions)
            reader.close()
        }
    }

    suspend fun importFromXlsx(uri: Uri, defaultCurrency: String) {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val workbook = WorkbookFactory.create(input)
            val sheet = workbook.getSheetAt(0)

            if (sheet.physicalNumberOfRows == 0) return

            val headerRow = sheet.getRow(0)
            val header = (0 until headerRow.lastCellNum).map {
                headerRow.getCell(it)?.toString()?.trim()?.lowercase() ?: ""
            }

            val dateIndex = header.indexOfFirst { it.contains("date") || it.contains("time") }
            val typeIndex = header.indexOfFirst { it.contains("type") }
            val amountIndex = header.indexOfFirst { it.contains("amount") }
            val currencyIndex = header.indexOfFirst { it.contains("currency") }
            val categoryIndex = header.indexOfFirst { it.contains("category") }
            val noteIndex = header.indexOfFirst { it.contains("note") }

            val transactions = mutableListOf<TransactionEntity>()

            for (i in 1 until sheet.physicalNumberOfRows) {
                val row = sheet.getRow(i) ?: continue
                try {
                    val dateStr = if (dateIndex >= 0) row.getCell(dateIndex)?.toString()?.trim() ?: "" else ""
                    val date = parseDateFlexible(dateStr)

                    val typeStr = if (typeIndex >= 0) row.getCell(typeIndex)?.toString()?.trim() ?: "EXPENSE" else "EXPENSE"
                    val type = try {
                        TransactionType.valueOf(typeStr.uppercase())
                    } catch (e: Exception) {
                        TransactionType.EXPENSE
                    }

                    val amount = if (amountIndex >= 0) {
                        row.getCell(amountIndex)?.toString()?.replace(",", "")?.toDoubleOrNull() ?: 0.0
                    } else 0.0

                    val currency = if (currencyIndex >= 0 && row.getCell(currencyIndex)?.toString()?.isNotBlank() == true) {
                        row.getCell(currencyIndex).toString().trim()
                    } else {
                        defaultCurrency
                    }

                    val categoryName = if (categoryIndex >= 0) row.getCell(categoryIndex)?.toString()?.trim() ?: "Others" else "Others"

                    var category = categoryRepository.getCategoryByNameAndType(categoryName, type)
                    if (category == null) {
                        val id = categoryRepository.insert(CategoryEntity(name = categoryName, type = type))
                        category = categoryRepository.getCategoryById(id)
                    }

                    val note = if (noteIndex >= 0) row.getCell(noteIndex)?.toString()?.trim() ?: "" else ""

                    if (category != null && amount > 0) {
                        transactions.add(
                            TransactionEntity(
                                type = type,
                                amount = amount,
                                currency = currency,
                                date = date,
                                categoryId = category.id,
                                note = note
                            )
                        )
                    }
                } catch (e: Exception) {
                    continue
                }
            }

            transactionRepository.insertAll(transactions)
            workbook.close()
        }
    }

    private fun parseDateFlexible(dateStr: String): Long {
        if (dateStr.isBlank()) return System.currentTimeMillis()

        val formats = listOf(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd",
            "dd/MM/yyyy HH:mm:ss",
            "dd/MM/yyyy",
            "MM/dd/yyyy HH:mm:ss",
            "MM/dd/yyyy",
            "dd-MM-yyyy",
            "MM-dd-yyyy"
        )

        for (format in formats) {
            try {
                val sdf = SimpleDateFormat(format, Locale.getDefault())
                sdf.isLenient = false
                return sdf.parse(dateStr)?.time ?: continue
            } catch (e: Exception) {
                continue
            }
        }

        return System.currentTimeMillis()
    }
}
