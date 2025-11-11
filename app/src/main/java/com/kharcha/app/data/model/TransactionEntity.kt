package com.kharcha.app.data.model
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime
@Entity(
tableName = "transactions",
foreignKeys = [
ForeignKey(
entity = CategoryEntity::class,
parentColumns = ["id"],
childColumns = ["categoryId"],
onDelete = ForeignKey.CASCADE
),
ForeignKey(
entity = AccountEntity::class,
parentColumns = ["id"],
childColumns = ["accountId"],
onDelete = ForeignKey.SET_NULL
)
],
indices = [
Index("date"),
Index("categoryId"),
Index("accountId")
]
)
data class TransactionEntity(
@PrimaryKey(autoGenerate = true)
val id: Long = 0,
val type: TransactionType,
val amount: Double,
val currency: String = "INR",
val date: LocalDateTime = LocalDateTime.now(),
val categoryId: Long,
val accountId: Long? = null,
val note: String = "",
val metadata: String = "{}",
val isRecurring: Boolean = false,
val recurrenceType: RecurrenceType? = null,
val lastProcessedDate: LocalDate? = null
)
enum class TransactionType {
INCOME, EXPENSE, TRANSFER
}
enum class RecurrenceType {
DAILY, WEEKLY, MONTHLY, YEARLY
}
