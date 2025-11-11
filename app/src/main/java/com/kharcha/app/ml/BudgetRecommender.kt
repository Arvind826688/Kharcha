package com.kharcha.app.ml

import com.kharcha.app.data.entity.TransactionEntity
import com.kharcha.app.data.entity.TransactionType
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRecommender @Inject constructor() {

    data class BudgetRecommendation(
        val categoryId: Long,
        val recommendedBudget: Double,
        val confidence: Double
    )

    fun recommendBudgets(
        transactions: List<TransactionEntity>,
        lookbackMonths: Int = 3
    ): List<BudgetRecommendation> {
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }

        val groupedByCategory = expenses.groupBy { it.categoryId }

        return groupedByCategory.mapNotNull { (categoryId, categoryTransactions) ->
            val monthlyAverages = calculateMonthlyAverages(categoryTransactions, lookbackMonths)

            if (monthlyAverages.isEmpty()) return@mapNotNull null

            val average = monthlyAverages.average()
            val stdDev = calculateStdDev(monthlyAverages)
            val recommendedBudget = average + (stdDev * 0.5)

            val confidence = if (monthlyAverages.size >= lookbackMonths) 0.9 else {
                0.5 + (monthlyAverages.size.toDouble() / lookbackMonths) * 0.4
            }

            BudgetRecommendation(
                categoryId = categoryId,
                recommendedBudget = recommendedBudget,
                confidence = confidence
            )
        }
    }

    private fun calculateMonthlyAverages(
        transactions: List<TransactionEntity>,
        lookbackMonths: Int
    ): List<Double> {
        val now = YearMonth.now()

        val monthlyTotals = transactions
            .groupBy { tx ->
                Instant.ofEpochMilli(tx.date)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .let { YearMonth.from(it) }
            }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        return (0 until lookbackMonths)
            .map { now.minusMonths(it.toLong()) }
            .mapNotNull { monthlyTotals[it] }
    }

    private fun calculateStdDev(values: List<Double>): Double {
        if (values.size < 2) return 0.0
        val mean = values.average()
        val variance = values.map { (it - mean) * (it - mean) }.average()
        return kotlin.math.sqrt(variance)
    }
}
