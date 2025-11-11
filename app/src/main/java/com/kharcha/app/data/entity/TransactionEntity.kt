package com.kharcha.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: TransactionType,
    val amount: Double,
    val currency: String,
    val date: Long,
    val categoryId: Long,
    val note: String = "",
    val metadata: String = "{}",
    val isRecurring: Boolean = false,
    val recurrenceType: RecurrenceType? = null,
    val lastProcessedDate: Long? = null
)

enum class TransactionType {
    INCOME, EXPENSE, TRANSFER
}

enum class RecurrenceType {
    DAILY, WEEKLY, MONTHLY, YEARLY
}
