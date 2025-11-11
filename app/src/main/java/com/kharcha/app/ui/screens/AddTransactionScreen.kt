package com.kharcha.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.kharcha.app.data.model.RecurrenceType
import com.kharcha.app.data.model.TransactionEntity
import com.kharcha.app.data.model.TransactionType
import com.kharcha.app.viewmodel.CategoryViewModel
import com.kharcha.app.viewmodel.TransactionViewModel
import kotlinx.coroutines.launch
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
navController: NavController,
transactionId: Long? = null,
transactionViewModel: TransactionViewModel = hiltViewModel(),
categoryViewModel: CategoryViewModel = hiltViewModel()
) {
val categories by categoryViewModel.categories.collectAsState(initial = emptyList())
val scope = rememberCoroutineScope()
var type by remember { mutableStateOf(TransactionType.EXPENSE) }
var amount by remember { mutableStateOf("") }
var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
var note by remember { mutableStateOf("") }
var isRecurring by remember { mutableStateOf(false) }
var recurrenceType by remember { mutableStateOf(RecurrenceType.MONTHLY) }
var showCategoryMenu by remember { mutableStateOf(false) }
var showRecurrenceMenu by remember { mutableStateOf(false) }
LaunchedEffect(transactionId) {
if (transactionId != null) {
val transaction = transactionViewModel.getTransactionById(transactionId)
transaction?.let {
type = it.type
amount = it.amount.toString()
selectedCategoryId = it.categoryId
note = it.note
isRecurring = it.isRecurring
recurrenceType = it.recurrenceType ?: RecurrenceType.MONTHLY
}
}
}
LaunchedEffect(categories) {
if (selectedCategoryId == null && categories.isNotEmpty()) {
selectedCategoryId = categories.first().id
}
}
Scaffold(
topBar = {
TopAppBar(
title = { Text(if (transactionId == null) "Add Transaction" else "Edit Tr
navigationIcon = {
IconButton(onClick = { navController.popBackStack() }) {
Icon(Icons.Default.ArrowBack, "Back")
}
}
)
}
) { padding ->
Column(
modifier = Modifier
.fillMaxSize()
.padding(padding)
.padding(16.dp)
.verticalScroll(rememberScrollState()),
verticalArrangement = Arrangement.spacedBy(16.dp)
) {
Text("Transaction Type", style = MaterialTheme.typography.titleMedium)
Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
FilterChip(
selected = type == TransactionType.EXPENSE,
onClick = { type = TransactionType.EXPENSE },
label = { Text("Expense") },
modifier = Modifier.weight(1f)
)
FilterChip(
selected = type == TransactionType.INCOME,
onClick = { type = TransactionType.INCOME },
label = { Text("Income") },
modifier = Modifier.weight(1f)
)
}
OutlinedTextField(
value = amount,
onValueChange = { amount = it },
label = { Text("Amount") },
keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
modifier = Modifier.fillMaxWidth()
)
ExposedDropdownMenuBox(
expanded = showCategoryMenu,
onExpandedChange = { showCategoryMenu = it }
) {
OutlinedTextField(
value = categories.find { it.id == selectedCategoryId }?.name ?: "",
onValueChange = {},
readOnly = true,
label = { Text("Category") },
trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded =
modifier = Modifier
.fillMaxWidth()
.menuAnchor()
)
ExposedDropdownMenu(
expanded = showCategoryMenu,
onDismissRequest = { showCategoryMenu = false }
) {
categories.forEach { category ->
DropdownMenuItem(
text = { Text(category.name) },
onClick = {
selectedCategoryId = category.id
showCategoryMenu = false
}
)
}
}
}
OutlinedTextField(
value = note,
onValueChange = { note = it },
label = { Text("Note (Optional)") },
modifier = Modifier.fillMaxWidth(),
maxLines = 3
)
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween
) {
Text("Recurring", modifier = Modifier.align(androidx.compose.ui.Alignment
Switch(checked = isRecurring, onCheckedChange = { isRecurring = it })
}
if (isRecurring) {
ExposedDropdownMenuBox(
expanded = showRecurrenceMenu,
onExpandedChange = { showRecurrenceMenu = it }
) {
OutlinedTextField(
value = recurrenceType.name,
onValueChange = {},
readOnly = true,
label = { Text("Recurrence Type") },
trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expande
modifier = Modifier
.fillMaxWidth()
.menuAnchor()
)
ExposedDropdownMenu(
expanded = showRecurrenceMenu,
onDismissRequest = { showRecurrenceMenu = false }
) {
RecurrenceType.values().forEach { type ->
DropdownMenuItem(
text = { Text(type.name) },
onClick = {
recurrenceType = type
showRecurrenceMenu = false
}
)
}
}
}
}
Button(
onClick = {
val amountValue = amount.toDoubleOrNull()
if (amountValue != null && amountValue > 0 && selectedCategoryId != n
scope.launch {
val transaction = TransactionEntity(
id = transactionId ?: 0,
type = type,
amount = amountValue,
categoryId = selectedCategoryId!!,
note = note,
isRecurring = isRecurring,
recurrenceType = if (isRecurring) recurrenceType else nul
)
if (transactionId == null) {
transactionViewModel.insertTransaction(transaction)
} else {
transactionViewModel.updateTransaction(transaction)
}
navController.popBackStack()
}
}
},
modifier = Modifier.fillMaxWidth()
) {
Text(if (transactionId == null) "Add" else "Update")
}
}
}
}
