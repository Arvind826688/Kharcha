package com.kharcha.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.kharcha.app.data.model.TransactionType
import com.kharcha.app.ui.theme.ExpenseRed
import com.kharcha.app.ui.theme.IncomeGreen
import com.kharcha.app.viewmodel.TransactionViewModel
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.core.entry.entryModelOf
import java.time.LocalDateTime
import java.time.YearMonth
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
navController: NavController,
viewModel: TransactionViewModel = hiltViewModel()
) {
val transactions by viewModel.allTransactions.collectAsState(initial = emptyList())
val monthlyData = remember(transactions) {
val now = YearMonth.now()
val last6Months = (0..5).map { now.minusMonths(it.toLong()) }.reversed()
last6Months.map { month ->
val monthTransactions = transactions.filter {
YearMonth.from(it.date) == month
}
val income = monthTransactions.filter { it.type == TransactionType.INCOME }.s
val expense = monthTransactions.filter { it.type == TransactionType.EXPENSE }
Triple(month.toString(), income, expense)
}
}
Scaffold(
topBar = {
TopAppBar(
title = { Text("Reports") },
navigationIcon = {
IconButton(onClick = { navController.popBackStack() }) {
Icon(Icons.Default.ArrowBack, "Back")
}
}
)
}
) { padding ->
LazyColumn(
modifier = Modifier
.fillMaxSize()
.padding(padding)
.padding(16.dp),
verticalArrangement = Arrangement.spacedBy(16.dp)
) {
item {
Text("Monthly Overview", style = MaterialTheme.typography.headlineSmall)
}
item {
val currentMonth = transactions.filter {
YearMonth.from(it.date) == YearMonth.now()
}
val totalIncome = currentMonth.filter { it.type == TransactionType.INCOME
val totalExpense = currentMonth.filter { it.type == TransactionType.EXPEN
Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangeme
Card(modifier = Modifier.weight(1f)) {
Column(modifier = Modifier.padding(16.dp)) {
Text("Income", style = MaterialTheme.typography.titleMedium)
Text(
"₹ %.2f".format(totalIncome),
style = MaterialTheme.typography.headlineMedium,
fontWeight = FontWeight.Bold,
color = IncomeGreen
)
}
}
Card(modifier = Modifier.weight(1f)) {
Column(modifier = Modifier.padding(16.dp)) {
Text("Expense", style = MaterialTheme.typography.titleMedium)
Text(
"₹ %.2f".format(totalExpense),
style = MaterialTheme.typography.headlineMedium,
fontWeight = FontWeight.Bold,
color = ExpenseRed
)
}
}
}
}
item {
Card(modifier = Modifier.fillMaxWidth()) {
Column(modifier = Modifier.padding(16.dp)) {
Text("Last 6 Months", style = MaterialTheme.typography.titleMediu
Spacer(modifier = Modifier.height(16.dp))
if (monthlyData.isNotEmpty()) {
val chartEntryModel = entryModelOf(
*monthlyData.mapIndexed { index, data ->
index to data.third.toFloat()
}.toTypedArray()
)
Chart(
chart = columnChart(),
model = chartEntryModel,
startAxis = rememberStartAxis(),
bottomAxis = rememberBottomAxis(),
modifier = Modifier
.fillMaxWidth()
.height(200.dp)
)
}
}
}
}
}
}
}
