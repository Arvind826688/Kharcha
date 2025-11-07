package com.example.kharcha.utils

import com.example.kharcha.data.model.ExpenseEntity
import com.example.kharcha.repository.ExpenseRepository
import java.util.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Helper for processing recurring expenses.
 * Automatically creates expense entries for missed recurrences.
 */
@Singleton
class RecurringExpenseHelper @Inject constructor(
    private val expenseRepository: ExpenseRepository
) {

    suspend fun processRecurringExpenses() {
        val recurringExpenses = expenseRepository.getRecurringExpenses()
        val now = System.currentTimeMillis()

        recurringExpenses.forEach { expense ->
            val lastProcessed = expense.lastProcessedDate ?: expense.timestamp
            val newExpenses = generateMissedExpenses(expense, lastProcessed, now)

            if (newExpenses.isNotEmpty()) {
                expenseRepository.insertExpenses(newExpenses)

                // Update last processed date
                expenseRepository.updateExpense(
                    expense.copy(lastProcessedDate = now)
                )
            }
        }
    }

    private fun generateMissedExpenses(
        template: ExpenseEntity,
        lastProcessed: Long,
        currentTime: Long
    ): List<ExpenseEntity> {
        val expenses = mutableListOf<ExpenseEntity>()
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = lastProcessed

        val intervalMillis = when (template.recurrenceType) {
            "DAILY" -> TimeUnit.DAYS.toMillis(1)
            "WEEKLY" -> TimeUnit.DAYS.toMillis(7)
            "MONTHLY" -> {
                // Approximate month as 30 days
                TimeUnit.DAYS.toMillis(30)
            }
            else -> return expenses
        }

        var nextTime = lastProcessed + intervalMillis

        while (nextTime <= currentTime) {
            // Create new expense for this occurrence
            expenses.add(
                ExpenseEntity(
                    amount = template.amount,
                    category = template.category,
                    note = template.note + " (Recurring)",
                    timestamp = nextTime,
                    currency = template.currency,
                    isRecurring = false // Created instance is not recurring itself
                )
            )

            nextTime += intervalMillis
        }

        return expenses
    }
}
