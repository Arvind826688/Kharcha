package com.kharcha.app.utils
import com.kharcha.app.data.model.RecurrenceType
import com.kharcha.app.data.model.TransactionEntity
import com.kharcha.app.data.repository.TransactionRepository
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class RecurrenceHelper @Inject constructor(
private val transactionRepository: TransactionRepository
) {
suspend fun processRecurringTransactions() {
val recurring = transactionRepository.getRecurringTransactions()
val today = LocalDate.now()
recurring.forEach { transaction ->
val lastProcessed = transaction.lastProcessedDate ?: transaction.date.toLocal
val nextDate = calculateNextDate(lastProcessed, transaction.recurrenceType!!)
if (!nextDate.isAfter(today)) {
// Create new transaction instance
val newTransaction = transaction.copy(
id = 0,
date = nextDate.atTime(transaction.date.toLocalTime()),
isRecurring = false
)
transactionRepository.insert(newTransaction)
// Update last processed date
val updated = transaction.copy(lastProcessedDate = nextDate)
transactionRepository.update(updated)
}
}
}
fun calculateNextDate(lastDate: LocalDate, recurrenceType: RecurrenceType): LocalDate
return when (recurrenceType) {
RecurrenceType.DAILY -> lastDate.plusDays(1)
RecurrenceType.WEEKLY -> lastDate.plusWeeks(1)
RecurrenceType.MONTHLY -> {
// Handle end-of-month edge cases properly
val nextMonth = lastDate.plusMonths(1)
val dayOfMonth = lastDate.dayOfMonth
val lastDayOfNextMonth = nextMonth.lengthOfMonth()
if (dayOfMonth > lastDayOfNextMonth) {
nextMonth.withDayOfMonth(lastDayOfNextMonth)
} else {
nextMonth.withDayOfMonth(dayOfMonth)
}
}
RecurrenceType.YEARLY -> lastDate.plusYears(1)
}
}
}
