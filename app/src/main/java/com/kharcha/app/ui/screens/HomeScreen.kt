package com.kharcha.app.ui.screens
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.kharcha.app.data.model.TransactionEntity
import com.kharcha.app.data.model.TransactionType
import com.kharcha.app.ui.theme.ExpenseRed
import com.kharcha.app.ui.theme.IncomeGreen
import com.kharcha.app.viewmodel.TransactionViewModel
import java.time.format.DateTimeFormatter
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
navController: NavController,
viewModel: TransactionViewModel = hiltViewModel()
) {
val transactions by viewModel.allTransactions.collectAsState(initial = emptyList())
val searchQuery by viewModel.searchQuery.collectAsState()
var showMenu by remember { mutableStateOf(false) }
Scaffold(
topBar = {
TopAppBar(
title = { Text("Kharcha") },
actions = {
IconButton(onClick = { navController.navigate("categories") }) {
Icon(Icons.Default.Category, "Categories")
}
IconButton(onClick = { navController.navigate("reports") }) {
Icon(Icons.Default.BarChart, "Reports")
}
IconButton(onClick = { showMenu = true }) {
Icon(Icons.Default.MoreVert, "More")
}
DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false}) {
DropdownMenuItem(
text = { Text("Scan Receipt") },
onClick = {
navController.navigate("receipt_scan")
showMenu = false
},
leadingIcon = { Icon(Icons.Default.CameraAlt, null) }
)
DropdownMenuItem(
text = { Text("Voice Input") },
onClick = {
navController.navigate("voice_input")
showMenu = false
},
leadingIcon = { Icon(Icons.Default.Mic, null) }
)
DropdownMenuItem(
text = { Text("Settings") },
onClick = {
navController.navigate("settings")
showMenu = false
},
leadingIcon = { Icon(Icons.Default.Settings, null) }
)
}
}
)
},
floatingActionButton = {
FloatingActionButton(onClick = { navController.navigate("add_transaction") }) {
Icon(Icons.Default.Add, "Add Transaction")
}
}
) { padding ->
Column(
modifier = Modifier
.fillMaxSize()
.padding(padding)
) {
OutlinedTextField(
value = searchQuery,
onValueChange = { viewModel.setSearchQuery(it) },
modifier = Modifier
.fillMaxWidth()
.padding(16.dp),
placeholder = { Text("Search transactions...") },
leadingIcon = { Icon(Icons.Default.Search, null) },
trailingIcon = {
if (searchQuery.isNotEmpty()) {
IconButton(onClick = { viewModel.setSearchQuery("") }) {
Icon(Icons.Default.Clear, null)
}
}
}
)
if (transactions.isEmpty()) {
Box(
modifier = Modifier.fillMaxSize(),
contentAlignment = Alignment.Center
) {
Text("No transactions yet")
}
} else {
LazyColumn(
contentPadding = PaddingValues(16.dp),
verticalArrangement = Arrangement.spacedBy(8.dp)
) {
items(transactions, key = { it.id }) { transaction ->
TransactionItem(
transaction = transaction,
onClick = { navController.navigate("edit_transaction/${transaction.id}") },
onDelete = { viewModel.deleteTransaction(transaction) }
)
}
}
}
}
}
}
@Composable
fun TransactionItem(
transaction: TransactionEntity,
onClick: () -> Unit,
onDelete: () -> Unit
) {
var showDeleteDialog by remember { mutableStateOf(false) }
Card(
modifier = Modifier
.fillMaxWidth()
.clickable(onClick = onClick)
) {
Row(
modifier = Modifier
.fillMaxWidth()
.padding(16.dp),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Column(modifier = Modifier.weight(1f)) {
Text(
text = "Category #${transaction.categoryId}",
style = MaterialTheme.typography.titleMedium,
fontWeight = FontWeight.Bold
)
if (transaction.note.isNotEmpty()) {
Text(
text = transaction.note,
style = MaterialTheme.typography.bodySmall
)
}
Text(
text = transaction.date.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
style = MaterialTheme.typography.bodySmall,
color = MaterialTheme.colorScheme.onSurfaceVariant
)
}
Column(horizontalAlignment = Alignment.End) {
Text(
text = "${transaction.currency} %.2f".format(transaction.amount),
style = MaterialTheme.typography.titleLarge,
fontWeight = FontWeight.Bold,
color = if (transaction.type == TransactionType.INCOME) IncomeGreen else ExpenseRed
)
IconButton(onClick = { showDeleteDialog = true }) {
Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
}
}
}
}
if (showDeleteDialog) {
AlertDialog(
onDismissRequest = { showDeleteDialog = false },
title = { Text("Delete Transaction") },
text = { Text("Are you sure you want to delete this transaction?") },
confirmButton = {
TextButton(onClick = {
onDelete()
showDeleteDialog = false
}) {
Text("Delete")
}
},
dismissButton = {
TextButton(onClick = { showDeleteDialog = false }) {
Text("Cancel")
}
}
)
}
}
