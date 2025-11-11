package com.kharcha.app.worker
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kharcha.app.utils.RecurrenceHelper
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
class RecurringTransactionWorker(
context: Context,
params: WorkerParameters
) : CoroutineWorker(context, params) {
@EntryPoint
@InstallIn(SingletonComponent::class)
interface RecurrenceHelperEntryPoint {
fun recurrenceHelper(): RecurrenceHelper
}
override suspend fun doWork(): Result {
val appContext = applicationContext
val hiltEntryPoint = EntryPointAccessors.fromApplication(
appContext,
RecurrenceHelperEntryPoint::class.java
)
val recurrenceHelper = hiltEntryPoint.recurrenceHelper()
return try {
recurrenceHelper.processRecurringTransactions()
Result.success()
} catch (e: Exception) {
Result.retry()
}
}
}