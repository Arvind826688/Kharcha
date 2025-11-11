package com.kharcha.app
import com.kharcha.app.data.model.TransactionEntity
import com.kharcha.app.data.model.TransactionType
import com.kharcha.app.ml.BaselinePredictor
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.YearMonth
class BaselinePredictorTest {
private val predictor = BaselinePredictor()
@Test
fun testWeightedMovingAverage() {
val now = LocalDateTime.now()
val transactions = listOf(
TransactionEntity(type = TransactionType.EXPENSE, amount = 1000.0, categoryId
TransactionEntity(type = TransactionType.EXPENSE, amount = 900.0, categoryId
TransactionEntity(type = TransactionType.EXPENSE, amount = 800.0, categoryId
)
val prediction = predictor.predictNextMonthExpense(transactions)
// Expected: 1000*0.5 + 900*0.3 + 800*0.2 = 500 + 270 + 160 = 930
assertEquals(930.0, prediction, 1.0)
}
@Test
fun testAnomalyDetection() {
val now = LocalDateTime.now()
val transactions = listOf(
TransactionEntity(type = TransactionType.EXPENSE, amount = 100.0, categoryId
TransactionEntity(type = TransactionType.EXPENSE, amount = 110.0, categoryId
TransactionEntity(type = TransactionType.EXPENSE, amount = 105.0, categoryId
TransactionEntity(type = TransactionType.EXPENSE, amount = 1000.0, categoryId
)
val anomalies = predictor.detectAnomalies(transactions)
assertEquals(1, anomalies.size)
assertEquals(1000.0, anomalies[^0].amount, 0.01)
}
@Test
fun testBudgetRecommendation() {
val now = LocalDateTime.now()
val transactions = listOf(
TransactionEntity(type = TransactionType.EXPENSE, amount = 1000.0, categoryId
TransactionEntity(type = TransactionType.EXPENSE, amount = 900.0, categoryId
TransactionEntity(type = TransactionType.EXPENSE, amount = 800.0, categoryId
)
val recommendations = predictor.recommendBudget(transactions, 3)
// Expected: (1000 + 900 + 800) / 3 * 1.1 = 900 * 1.1 = 990
assertEquals(990.0, recommendations[1L] ?: 0.0, 1.0)
}
}
