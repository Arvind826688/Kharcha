package com.kharcha.app
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter
class ImportExportTest {
private val dateFormatters = listOf(
DateTimeFormatter.ISO_LOCAL_DATE,
DateTimeFormatter.ofPattern("dd/MM/yyyy"),
DateTimeFormatter.ofPattern("MM/dd/yyyy"),
DateTimeFormatter.ofPattern("dd-MM-yyyy")
)
@Test
fun testDateParsing() {
val testDates = listOf(
"2024-01-15",
"15/01/2024",
"01/15/2024",
"15-01-2024"
)
testDates.forEach { dateString ->
var parsed = false
for (formatter in dateFormatters) {
try {
LocalDate.parse(dateString, formatter)
parsed = true
break
} catch (e: Exception) {
continue
}
}
assert(parsed) { "Failed to parse: $dateString" }
}
}
}
