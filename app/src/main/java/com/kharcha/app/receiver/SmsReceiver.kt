package com.kharcha.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.kharcha.app.data.datastore.SettingsDataStore
import com.kharcha.app.data.entity.CategoryEntity
import com.kharcha.app.data.entity.TransactionEntity
import com.kharcha.app.data.entity.TransactionType
import com.kharcha.app.data.repository.CategoryRepository
import com.kharcha.app.data.repository.TransactionRepository
import com.kharcha.app.sms.SmsParser
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {

    @Inject
    lateinit var smsParser: SmsParser

    @Inject
    lateinit var transactionRepository: TransactionRepository

    @Inject
    lateinit var categoryRepository: CategoryRepository

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        CoroutineScope(Dispatchers.IO).launch {
            val smsEnabled = settingsDataStore.smsAutoParseEnabled.first()
            if (!smsEnabled) return@launch

            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)

            for (smsMessage in messages) {
                val messageBody = smsMessage.messageBody ?: continue

                val parsed = smsParser.parseSms(messageBody) ?: continue

                val defaultCurrency = settingsDataStore.defaultCurrency.first()

                val type = if (parsed.type == "INCOME") TransactionType.INCOME else TransactionType.EXPENSE
                var category = categoryRepository.getCategoryByNameAndType("Auto-detected", type)
                if (category == null) {
                    val id = categoryRepository.insert(
                        CategoryEntity(name = "Auto-detected", type = type)
                    )
                    category = categoryRepository.getCategoryById(id)
                }

                if (category != null) {
                    transactionRepository.insert(
                        TransactionEntity(
                            type = type,
                            amount = parsed.amount,
                            currency = defaultCurrency,
                            date = parsed.date,
                            categoryId = category.id,
                            note = parsed.merchant ?: "Auto-detected from SMS"
                        )
                    )
                }
            }
        }
    }
}
