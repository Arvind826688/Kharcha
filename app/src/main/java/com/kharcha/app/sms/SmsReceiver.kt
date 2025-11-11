package com.kharcha.app.sms
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.kharcha.app.data.datastore.SettingsDataStore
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
lateinit var settingsDataStore: SettingsDataStore
override fun onReceive(context: Context, intent: Intent) {
if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
CoroutineScope(Dispatchers.IO).launch {
val enabled = settingsDataStore.smsAutoParseEnabled.first()
if (!enabled) return@launch
val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
for (sms in messages) {
val body = sms.messageBody
val sender = sms.originatingAddress ?: ""
smsParser.parseSms(sender, body)
}
}
}
}
