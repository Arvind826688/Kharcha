package com.kharcha.app.ml

import com.kharcha.app.data.entity.TransactionEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow
import kotlin.math.sqrt

@Singleton
class AnomalyDetector @Inject constructor() {

    data class AnomalyResult(
        val transaction: TransactionEntity,
        val zScore: Double,
        val isAnomaly: Boolean
    )

    fun detectAnomalies(
        transactions: List<TransactionEntity>,
        threshold: Double = 2.5
    ): List<AnomalyResult> {
        if (transactions.size < 3) return emptyList()

        val groupedByCategory = transactions.groupBy { it.categoryId }

        val results = mutableListOf<AnomalyResult>()

        for ((categoryId, categoryTransactions) in groupedByCategory) {
            if (categoryTransactions.size < 3) continue

            val amounts = categoryTransactions.map { it.amount }
            val mean = amounts.average()
            val stdDev = calculateStdDev(amounts, mean)

            if (stdDev == 0.0) continue

            for (tx in categoryTransactions) {
                val zScore = (tx.amount - mean) / stdDev
                results.add(
                    AnomalyResult(
                        transaction = tx,
                        zScore = zScore,
                        isAnomaly = kotlin.math.abs(zScore) > threshold
                    )
                )
            }
        }

        return results.filter { it.isAnomaly }
    }

    private fun calculateStdDev(values: List<Double>, mean: Double): Double {
        if (values.size < 2) return 0.0
        val variance = values.map { (it - mean).pow(2) }.average()
        return sqrt(variance)
    }
}
