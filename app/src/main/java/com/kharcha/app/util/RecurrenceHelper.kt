package com.kharcha.app.util

import com.kharcha.app.data.entity.RecurrenceType
import com.kharcha.app.data.entity.TransactionEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

object RecurrenceHelper {

    fun processRecurringTransactions(
        recurringTransactions: List<TransactionEntity>,
        currentTime: Long = System.currentTimeMillis()
    ): List<TransactionEntity> {
        val newTransactions = mutableListOf<TransactionEntity>()

        for (template in recurringTransactions) {
            val lastProcessed = template.lastProcessedDate ?: template.date
            val occurrences = generateOccurrences(template, lastProcessed, currentTime)
            newTransactions.addAll(occurrences)
        }

        return newTransactions
    }

    private fun generateOccurrences(
        template: TransactionEntity,
        lastProcessed: Long,
        currentTime: Long
    ): List<TransactionEntity> {
        val occurrences = mutableListOf<TransactionEntity>()
        val recurrenceType = template.recurrenceType ?: return occurrences

        var nextDate = getNextOccurrence(lastProcessed, recurrenceType)

        while (nextDate <= currentTime) {
            occurrences.add(
                template.copy(
                    id = 0,
                    date = nextDate,
                    isRecurring = false,
                    recurrenceType = null,
                    lastProcessedDate = null,
                    note = "${template.note} (Auto-generated)"
                )
            )
            nextDate = getNextOccurrence(nextDate, recurrenceType)
        }

        return occurrences
    }

    fun getNextOccurrence(currentDate: Long, recurrenceType: RecurrenceType): Long {
        val localDate = Instant.ofEpochMilli(currentDate)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        val nextDate = when (recurrenceType) {
            RecurrenceType.DAILY -> localDate.plusDays(1)
            RecurrenceType.WEEKLY -> localDate.plusWeeks(1)
            RecurrenceType.MONTHLY -> {
                // Correct handling for end-of-month dates
                val targetMonth = localDate.plusMonths(1)
                val dayOfMonth = localDate.dayOfMonth
                val lastDayOfTargetMonth = targetMonth.lengthOfMonth()
                
                if (dayOfMonth > lastDayOfTargetMonth) {
                    targetMonth.withDayOfMonth(lastDayOfTargetMonth)
                } else {
                    targetMonth.withDayOfMonth(dayOfMonth)
                }
            }
            RecurrenceType.YEARLY -> localDate.plusYears(1)
        }

        return nextDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun daysBetween(start: Long, end: Long): Long {
        val startDate = Instant.ofEpochMilli(start)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        val endDate = Instant.ofEpochMilli(end)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        return ChronoUnit.DAYS.between(startDate, endDate)
    }
}
