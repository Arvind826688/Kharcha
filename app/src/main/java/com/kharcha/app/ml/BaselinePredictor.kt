package com.kharcha.app.ml

import com.kharcha.app.data.model.TransactionEntity
import com.kharcha.app.data.model.TransactionType
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow
import kotlin.math.sqrt

@Singleton
class BaselinePredictor @Inject constructor() {
    companion object {
        // Configurable weights for weighted moving average
        // More weight to recent months
        private val WEIGHTS = listOf(0.5, 0.3, 0.2)
        private const val ANOMALY_THRESHOLD = 2.0 // Z-score threshold
    }

    fun predictNextMonthExpense(transactions: List<TransactionEntity>): Double {
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }

        val monthlyTotals = expenses
            .groupBy { YearMonth.from(it.date) }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .toSortedMap(compareByDescending { it })

        if (monthlyTotals.size < WEIGHTS.size) {
            return monthlyTotals.values.average()
        }

        val lastMonths = monthlyTotals.values.take(WEIGHTS.size).toList()
        val weightedSum = lastMonths.zip(WEIGHTS).sumOf { (amount, weight) -> amount * weight }
        return weightedSum
    }

    fun detectAnomalies(transactions: List<TransactionEntity>): List<TransactionEntity> {
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }
        val categoryGroups = expenses.groupBy { it.categoryId }
        val anomalies = mutableListOf<TransactionEntity>()

        categoryGroups.forEach { (_, categoryTransactions) ->
            if (categoryTransactions.size < 3) return@forEach

            val amounts = categoryTransactions.map { it.amount }
            val mean = amounts.average()
            val stdDev = sqrt(amounts.map { (it - mean).pow(2) }.average())

            if (stdDev == 0.0) return@forEach

            categoryTransactions.forEach { transaction ->
                val zScore = (transaction.amount - mean) / stdDev
                if (zScore > ANOMALY_THRESHOLD) {
                    anomalies.add(transaction)
                }
            }
        }

        return anomalies
    }

    fun recommendBudget(transactions: List<TransactionEntity>, months: Int = 3): Map<Long, Double> {
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }

        return expenses
            .groupBy { it.categoryId }
            .mapValues { (_, categoryTransactions) ->
                val monthlyGroups = categoryTransactions
                    .groupBy { YearMonth.from(it.date) }
                    .mapValues { entry -> entry.value.sumOf { it.amount } }

                if (monthlyGroups.isEmpty()) return@mapValues 0.0

                val lastNMonths = monthlyGroups.entries
                    .sortedByDescending { it.key }
                    .take(months)
                    .map { it.value }

                lastNMonths.average() * 1.1 // Add 10% buffer
            }
    }
}