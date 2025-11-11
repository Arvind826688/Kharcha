package com.kharcha.app.ocr
import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class ReceiptScanner @Inject constructor() {
private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTI
suspend fun scanReceipt(bitmap: Bitmap): ReceiptData {
val image = InputImage.fromBitmap(bitmap, 0)
val result = recognizer.process(image).await()
val text = result.text
return parseReceiptText(text)
}
private fun parseReceiptText(text: String): ReceiptData {
val lines = text.lines().map { it.trim() }
var amount: Double? = null
var date: LocalDate? = null
var merchant: String? = null
// Extract amount using regex patterns
val amountPatterns = listOf(
Regex("""(?i)(total|amount|balance|paid)\s*:?\s*(?:rs\.?|₹)?\s*([0-9,]+\.?[0-
Regex("""(?:rs\.?|₹)\s*([0-9,]+\.?[0-9]*)"""),
Regex("""([0-9,]+\.[0-9]{2})""")
)
for (line in lines) {
for (pattern in amountPatterns) {
val match = pattern.find(line)
if (match != null) {
val amountStr = match.groupValues.last().replace(",", "")
amount = amountStr.toDoubleOrNull()
if (amount != null) break
}
}
if (amount != null) break
}
// Extract date
val datePatterns = listOf(
DateTimeFormatter.ofPattern("dd/MM/yyyy"),
DateTimeFormatter.ofPattern("dd-MM-yyyy"),
DateTimeFormatter.ofPattern("yyyy-MM-dd"),
DateTimeFormatter.ofPattern("dd MMM yyyy")
)
for (line in lines) {
for (formatter in datePatterns) {
try {
date = LocalDate.parse(line, formatter)
break
} catch (e: Exception) {
continue
}
}
if (date != null) break
}
// Extract merchant (usually first non-empty line)
merchant = lines.firstOrNull { it.isNotBlank() && it.length > 3 }
return ReceiptData(
amount = amount,
date = date,
merchant = merchant,
rawText = text
)
}
}
data class ReceiptData(
val amount: Double?,
val date: LocalDate?,
val merchant: String?,
val rawText: String
)