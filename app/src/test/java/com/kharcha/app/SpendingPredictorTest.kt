package com.kharcha.app

import com.kharcha.app.data.entity.TransactionEntity
import com.kharcha.app.data.entity.TransactionType
import com.kharcha.app.ml.SpendingPredictor
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class SpendingPredictorTest {

    private val predictor = SpendingPredictor()

    @Test
    fun testGroupByMonth() {
        val jan1 = LocalDate.of(2024, 1, 15)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val feb1 = LocalDate.of(2024, 2, 15)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val transactions = listOf(
            TransactionEntity(
                type = TransactionType.EXPENSE,
                amount = 100.0,
                currency = "INR",
                date = jan1,
                categoryId = 1
            ),
            TransactionEntity(
                type = TransactionType.EXPENSE,
                amount = 200.0,
                currency = "INR",
                date = jan1,
                categoryId = 1
            ),
            TransactionEntity(
                type = TransactionType.EXPENSE,
                amount = 150.0,
                currency = "INR",
                date = feb1,
                categoryId = 1
            )
        )

        val grouped = predictor.groupByMonth(transactions)

        assertTrue(grouped.containsKey(YearMonth.of(2024, 1)))
        assertTrue(grouped.containsKey(YearMonth.of(2024, 2)))
        assertTrue(grouped[YearMonth.of(2024, 1)] == 300.0)
        assertTrue(grouped[YearMonth.of(2024, 2)] == 150.0)
    }

    @Test
    fun testPrediction() {
        val transactions = (1..6).map { month ->
            TransactionEntity(
                type = TransactionType.EXPENSE,
                amount = 1000.0 + (month * 10),
                currency = "INR",
                date = LocalDate.of(2024, month, 15)
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli(),
                categoryId = 1
            )
        }

        val prediction = predictor.predictNextMonthSpending(transactions)

        assertTrue(prediction > 1000.0)
        assertTrue(prediction < 1200.0)
    }
}
