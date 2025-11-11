package com.kharcha.app
import com.kharcha.app.data.model.RecurrenceType
import com.kharcha.app.utils.RecurrenceHelper
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
class RecurrenceHelperTest {
private val recurrenceHelper = RecurrenceHelper(mockk(relaxed = true))
@Test
fun testMonthlyRecurrence_normalMonth() {
val date = LocalDate.of(2024, 1, 15)
val next = recurrenceHelper.calculateNextDate(date, RecurrenceType.MONTHLY)
assertEquals(LocalDate.of(2024, 2, 15), next)
}
@Test
fun testMonthlyRecurrence_endOfMonth() {
val date = LocalDate.of(2024, 1, 31)
val next = recurrenceHelper.calculateNextDate(date, RecurrenceType.MONTHLY)
assertEquals(LocalDate.of(2024, 2, 29), next)
}
@Test
fun testMonthlyRecurrence_leapYear() {
val date = LocalDate.of(2024, 2, 29)
val next = recurrenceHelper.calculateNextDate(date, RecurrenceType.MONTHLY)
assertEquals(LocalDate.of(2024, 3, 29), next)
}
@Test
fun testMonthlyRecurrence_endOfJanToFeb() {
val date = LocalDate.of(2024, 1, 31)
val next = recurrenceHelper.calculateNextDate(date, RecurrenceType.MONTHLY)
assertEquals(LocalDate.of(2024, 2, 29), next)
}
@Test
fun testDailyRecurrence() {
val date = LocalDate.of(2024, 1, 15)
val next = recurrenceHelper.calculateNextDate(date, RecurrenceType.DAILY)
assertEquals(LocalDate.of(2024, 1, 16), next)
}
@Test
fun testWeeklyRecurrence() {
val date = LocalDate.of(2024, 1, 15)
val next = recurrenceHelper.calculateNextDate(date, RecurrenceType.WEEKLY)
assertEquals(LocalDate.of(2024, 1, 22), next)
}
@Test
fun testYearlyRecurrence() {
val date = LocalDate.of(2024, 1, 15)
val next = recurrenceHelper.calculateNextDate(date, RecurrenceType.YEARLY)
assertEquals(LocalDate.of(2025, 1, 15), next)
}
}