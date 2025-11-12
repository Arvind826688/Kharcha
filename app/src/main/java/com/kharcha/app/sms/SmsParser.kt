package com.kharcha.app.sms

import com.kharcha.app.data.model.TransactionEntity
import com.kharcha.app.data.model.TransactionType
import com.kharcha.app.data.repository.CategoryRepository
import com.kharcha.app.data.repository.TransactionRepository
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsParser @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) {
    // Common Indian bank/UPI SMS patterns
    private val upiPatterns = listOf(
        Regex("""(?i)debited.*?rs\.?\s*([0-9,]+\.?[0-9]*)"""),
        Regex("""(?i)credited.*?rs\.?\s*([0-9,]+\.?[0-9]*)"""),
        Regex("""(?i)spent.*?rs\.?\s*([0-9,]+\.?[0-9]*)"""),
        Regex("""(?i)received.*?rs\.?\s*([0-9,]+\.?[0-9]*)"""),
        Regex("""(?i)paid.*?rs\.?\s*([0-9,]+\.?[0-9]*)"""),
        Regex("""(?i)transferred.*?rs\.?\s*([0-9,]+\.?[0-9]*)""")
    )

    suspend fun parseSms(sender: String, body: String) {
        // Check if SMS is from known bank/payment service
        if (!isFinancialSms(sender)) return

        val lowerBody = body.lowercase()

        // Determine transaction type
        val type = when {
            lowerBody.contains("debited") || lowerBody.contains("spent") || lowerBody.contains("paid") -> TransactionType.EXPENSE
            lowerBody.contains("credited") || lowerBody.contains("received") -> TransactionType.INCOME
            else -> return
        }

        // Extract amount
        var amount: Double? = null
        for (pattern in upiPatterns) {
            val match = pattern.find(body)
            if (match != null) {
                val amountStr = match.groupValues[1].replace(",", "")
                amount = amountStr.toDoubleOrNull()
                if (amount != null) break
            }
        }

        if (amount == null || amount <= 0) return

        // Extract merchant/payee
        val merchantPatterns = listOf(
            Regex("""(?i)(?:to|at|from)\s+([A-Z][A-Za-z0-9\s]{2,30})"""),
            Regex("""(?i)UPI-([A-Za-z0-9\s]{2,30})""")
        )

        var merchant: String? = null
        for (pattern in merchantPatterns) {
            val match = pattern.find(body)
            if (match != null) {
                merchant = match.groupValues[1].trim()
                break
            }
        }

        // Find or create category
        val categoryName = merchant ?: "UPI Transaction"
        var category = categoryRepository.findByNameAndType(categoryName, type)
        if (category == null) {
            val catId = categoryRepository.insert(
                com.kharcha.app.data.model.CategoryEntity(
                    name = categoryName,
                    type = type
                )
            )
            category = categoryRepository.getById(catId)
        }

        // Create transaction with SMS metadata
        val transaction = TransactionEntity(
            type = type,
            amount = amount,
            currency = "INR",
            date = LocalDateTime.now(),
            categoryId = category?.id ?: 1,
            note = "Auto-imported from SMS",
            metadata = """{'source':'sms','sender':'$sender','merchant':'$merchant'}"""
        )

        transactionRepository.insert(transaction)
    }

    private fun isFinancialSms(sender: String): Boolean {
        val financialSenders = listOf(
            "SBIINB", "HDFCBK", "ICICIB", "AXISBK", "KOTAKB", "PNBSMS",
            "CANBNK", "UNIONB", "BOIIND", "MAHABK",
            "ATMSBI", "PAYTM", "GOOGLE", "AMAZONP", "PHONEPE", "BHARPE"
        )
        return financialSenders.any { sender.contains(it, ignoreCase = true) }
    }
}