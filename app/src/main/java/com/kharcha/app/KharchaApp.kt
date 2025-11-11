package com.kharcha.app
import android.app.Application
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.kharcha.app.worker.RecurringTransactionWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
@HiltAndroidApp
class KharchaApp : Application(), Configuration.Provider {
override fun onCreate() {
super.onCreate()
scheduleRecurringWork()
}
override fun getWorkManagerConfiguration(): Configuration {
return Configuration.Builder()
.setMinimumLoggingLevel(android.util.Log.INFO)
.build()
}
private fun scheduleRecurringWork() {
val workRequest = PeriodicWorkRequestBuilder<RecurringTransactionWorker>(
1, TimeUnit.DAYS
).build()
WorkManager.getInstance(this).enqueueUniquePeriodicWork(
"recurring_transaction_work",
ExistingPeriodicWorkPolicy.KEEP,
workRequest
)
}
}