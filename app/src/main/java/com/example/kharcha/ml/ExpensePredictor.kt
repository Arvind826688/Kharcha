package com.example.kharcha.ml

import com.example.kharcha.data.model.ExpenseEntity
import java.util.Calendar

class ExpensePredictor {

    fun predictNextMonthExpense(expenses: List<ExpenseEntity>): Double {
        if (expenses.size < 3) {
            return 0.0
        }

        val monthlyExpenses = expenses.groupBy {
            val cal = Calendar.getInstance()
            cal.timeInMillis = it.timestamp
            cal.get(Calendar.MONTH)
        }.mapValues { entry ->
            entry.value.sumOf { it.amount }
        }

        if (monthlyExpenses.size < 3) {
            return 0.0
        }

        val lastThreeMonths = monthlyExpenses.entries.sortedByDescending { it.key }.take(3)
        val averageExpense = lastThreeMonths.sumOf { it.value } / 3

        return averageExpense
    }
}
