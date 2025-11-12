package com.kharcha.app.voice

import com.kharcha.app.data.model.TransactionType
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceInputParser @Inject constructor() {
    fun parseVoiceInput(text: String): VoiceTransactionData {
        val lowerText = text.lowercase()

        // Determine transaction type
        val type = when {
            lowerText.contains("spent") || lowerText.contains("paid") || lowerText.contains("expense") -> TransactionType.EXPENSE
            lowerText.contains("received") || lowerText.contains("earned") || lowerText.contains("income") -> TransactionType.INCOME
            else -> TransactionType.EXPENSE
        }

        // Extract amount
        val amountRegex = Regex("""(\d+(?:\.\d{1,2})?)""")
        val amount = amountRegex.find(lowerText)?.groupValues?.get(1)?.toDoubleOrNull()

        // Extract category
        val categoryKeywords = mapOf(
            "food" to listOf("food", "lunch", "dinner", "breakfast", "restaurant", "ate"),
            "transport" to listOf("transport", "uber", "taxi", "bus", "metro", "train"),
            "shopping" to listOf("shopping", "bought", "purchase"),
            "entertainment" to listOf("movie", "entertainment", "game"),
            "groceries" to listOf("groceries", "grocery", "supermarket")
        )

        var category = "Uncategorized"
        for ((cat, keywords) in categoryKeywords) {
            if (keywords.any { lowerText.contains(it) }) {
                category = cat.capitalize()
                break
            }
        }

        // Extract date (today, yesterday, etc.)
        val date = when {
            lowerText.contains("yesterday") -> LocalDate.now().minusDays(1)
            lowerText.contains("today") -> LocalDate.now()
            else -> LocalDate.now()
        }

        // Extract note
        val note = text

        return VoiceTransactionData(
            type = type,
            amount = amount,
            category = category,
            date = date.atStartOfDay(),
            note = note
        )
    }
}

data class VoiceTransactionData(
    val type: TransactionType,
    val amount: Double?,
    val category: String,
    val date: LocalDateTime,
    val note: String
)