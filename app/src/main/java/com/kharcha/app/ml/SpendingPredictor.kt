package com.kharcha.app.ml

import com.kharcha.app.data.entity.TransactionEntity
import com.kharcha.app.data.entity.TransactionType
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpendingPredictor @Inject constructor() {

    data class PredictorConfig(
        val windowSize: Int = 6,
        val weights: List<Double> = listOf(0.1, 0.15, 0.2, 0.2, 0.175, 0.175)
    )

    private val config = PredictorConfig()

    fun predictNextMonthSpending(transactions: List<TransactionEntity>): Double {
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }

        if (expenses.isEmpty()) return 0.0

        val monthlyTotals = groupByMonth(expenses)

        if (monthlyTotals.size < 2) {
            return monthlyTotals.values.firstOrNull() ?: 0.0
        }

        return calculateWeightedMovingAverage(monthlyTotals.values.toList())
    }

    fun groupByMonth(transactions: List<TransactionEntity>): Map<YearMonth, Double> {
        return transactions.groupBy { tx ->
            Instant.ofEpochMilli(tx.date)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .let { YearMonth.from(it) }
        }.mapValues { entry ->
            entry.value.sumOf { it.amount }
        }
    }

    private fun calculateWeightedMovingAverage(values: List<Double>): Double {
        if (values.isEmpty()) return 0.0
        if (values.size == 1) return values[0]

        val recentValues = values.takeLast(config.windowSize)
        val weights = config.weights.take(recentValues.size)

        val normalizedWeights = weights.map { it / weights.sum() }

        return recentValues.zip(normalizedWeights) { value, weight ->
            value * weight
        }.sum()
    }

    interface MLModelInterface {
        fun predict(features: FloatArray): Float
    }

    class TFLiteModelStub : MLModelInterface {
        override fun predict(features: FloatArray): Float {
            return features.average().toFloat()
        }
    }
}
