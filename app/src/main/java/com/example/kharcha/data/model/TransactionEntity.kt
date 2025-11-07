package com.example.kharcha.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a transaction in the database.
 * Supports one-time and recurring transactions.
 */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val currency: String = "₹",
    val isRecurring: Boolean = false,
    val recurrenceType: String? = null, // "DAILY", "WEEKLY", "MONTHLY"
    val lastProcessedDate: Long? = null, // For tracking recurring transaction generation
    val transactionType: String // "INCOME" or "EXPENSE"
)
