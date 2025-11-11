package com.example.kharcha.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.kharcha.R
import com.example.kharcha.repository.TransactionRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@EntryPoint
@InstallIn(SingletonComponent::class)
interface BalanceWidgetEntryPoint {
    fun transactionRepository(): TransactionRepository
}

class BalanceWidgetProvider : AppWidgetProvider() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val entryPoint =
            EntryPointAccessors.fromApplication(context, BalanceWidgetEntryPoint::class.java)
        val transactionRepository = entryPoint.transactionRepository()

        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, transactionRepository)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, BalanceWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            onUpdate(context, appWidgetManager, appWidgetIds)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        transactionRepository: TransactionRepository
    ) {
        val views = RemoteViews(context.packageName, R.layout.balance_widget)

        scope.launch {
            val startTime = 0L
            val endTime = Long.MAX_VALUE
            val totalIncome =
                transactionRepository.getTotalIncomesByDateRange(startTime, endTime).first() ?: 0.0
            val totalExpense =
                transactionRepository.getTotalExpensesByDateRange(startTime, endTime).first() ?: 0.0
            val balance = totalIncome - totalExpense

            views.setTextViewText(R.id.balance_text, "Balance: ₹%.2f".format(balance))
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
