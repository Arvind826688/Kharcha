package com.kharcha.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.kharcha.app.data.model.CategoryEntity
import com.kharcha.app.data.model.TransactionType
import com.kharcha.app.viewmodel.CategoryViewModel
import kotlinx.coroutines.launch
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
navController: NavController,
viewModel: CategoryViewModel = hiltViewModel()
) {
val categories by viewModel.categories.collectAsState(initial = emptyList())
val scope = rememberCoroutineScope()
var showAddDialog by remember { mutableStateOf(false) }
var newCategoryName by remember { mutableStateOf("") }
var newCategoryType by remember { mutableStateOf(TransactionType.EXPENSE) }
Scaffold(
topBar = {
TopAppBar(
title = { Text("Categories") },
navigationIcon = {
IconButton(onClick = { navController.popBackStack() }) {
Icon(Icons.Default.ArrowBack, "Back")
}
}
)
},
floatingActionButton = {
FloatingActionButton(onClick = { showAddDialog = true }) {
Icon(Icons.Default.Add, "Add Category")
}
}
) { padding ->
LazyColumn(
modifier = Modifier
.fillMaxSize()
.padding(padding),
contentPadding = PaddingValues(16.dp),
verticalArrangement = Arrangement.spacedBy(8.dp)
) {
items(categories, key = { it.id }) { category ->
Card(modifier = Modifier.fillMaxWidth()) {
Row(
modifier = Modifier
.fillMaxWidth()
.padding(16.dp),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Column {
Text(category.name, style = MaterialTheme.typography.titleMed
Text(category.type.name, style = MaterialTheme.typography.bod
}
if (!category.isDefault) {
IconButton(onClick = {
scope.launch { viewModel.deleteCategory(category) }
}) {
Icon(Icons.Default.Delete, null, tint = MaterialTheme.col
}
}
}
}
}
}
}
if (showAddDialog) {
AlertDialog(
onDismissRequest = { showAddDialog = false },
title = { Text("Add Category") },
text = {
Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
OutlinedTextField(
value = newCategoryName,
onValueChange = { newCategoryName = it },
label = { Text("Category Name") }
)
Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
FilterChip(
selected = newCategoryType == TransactionType.EXPENSE,
onClick = { newCategoryType = TransactionType.EXPENSE },
label = { Text("Expense") }
)
FilterChip(
selected = newCategoryType == TransactionType.INCOME,
onClick = { newCategoryType = TransactionType.INCOME },
label = { Text("Income") }
)
}
}
},
confirmButton = {
TextButton(onClick = {
if (newCategoryName.isNotBlank()) {
scope.launch {
viewModel.addCategory(newCategoryName.trim(), newCategoryType
newCategoryName = ""
showAddDialog = false
}
}
}) {
Text("Add")
}
},
dismissButton = {
TextButton(onClick = {
newCategoryName = ""
showAddDialog = false
}) {
Text("Cancel")
}
}
)
}
}
