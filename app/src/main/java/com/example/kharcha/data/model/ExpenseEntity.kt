package com.example.kharcha.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val currency: String = "₹",
    val isRecurring: Boolean = false,
    val recurrenceType: String? = null,
    val lastProcessedDate: Long? = null,
    val transactionDetails: String? = null,
    val upiRefNo: String? = null,
    val orderId: String? = null,
    val remarks: String? = null,
    val account: String? = null
)
