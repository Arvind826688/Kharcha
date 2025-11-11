package com.kharcha.app.ui.screens
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.kharcha.app.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
navController: NavController,
viewModel: SettingsViewModel = hiltViewModel()
) {
val context = LocalContext.current
val scope = rememberCoroutineScope()
val currency by viewModel.currency.collectAsState(initial = "INR")
val smsAutoParseEnabled by viewModel.smsAutoParseEnabled.collectAsState(initial = fal
val biometricEnabled by viewModel.biometricEnabled.collectAsState(initial = false)
var showCurrencyDialog by remember { mutableStateOf(false) }
var showSetPinDialog by remember { mutableStateOf(false) }
val smsPermissionLauncher = rememberLauncherForActivityResult(
ActivityResultContracts.RequestMultiplePermissions()
) { permissions ->
val allGranted = permissions.values.all { it }
if (allGranted) {
scope.launch { viewModel.setSmsAutoParseEnabled(true) }
}
}
val exportCsvLauncher = rememberLauncherForActivityResult(
ActivityResultContracts.CreateDocument("text/csv")
) { uri ->
uri?.let { scope.launch { viewModel.exportToCsv(it) } }
}
val exportJsonLauncher = rememberLauncherForActivityResult(
ActivityResultContracts.CreateDocument("application/json")
) { uri ->
uri?.let { scope.launch { viewModel.exportToJson(it) } }
}
val exportXlsxLauncher = rememberLauncherForActivityResult(
ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocu
) { uri ->
uri?.let { scope.launch { viewModel.exportToXlsx(it) } }
}
val importLauncher = rememberLauncherForActivityResult(
ActivityResultContracts.GetContent()
) { uri ->
uri?.let { scope.launch { viewModel.importData(it) } }
}
Scaffold(
topBar = {
TopAppBar(
title = { Text("Settings") },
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
.verticalScroll(rememberScrollState())
) {
Text(
"General",
style = MaterialTheme.typography.titleMedium,
modifier = Modifier.padding(16.dp)
)
ListItem(
headlineContent = { Text("Currency") },
supportingContent = { Text(currency) },
trailingContent = {
TextButton(onClick = { showCurrencyDialog = true }) {
Text("Change")
}
}
)
HorizontalDivider()
Text(
"Security",
style = MaterialTheme.typography.titleMedium,
modifier = Modifier.padding(16.dp)
)
ListItem(
headlineContent = { Text("PIN Lock") },
trailingContent = {
TextButton(onClick = { showSetPinDialog = true }) {
Text("Set PIN")
}
}
)
ListItem(
headlineContent = { Text("Biometric Authentication") },
trailingContent = {
Switch(
checked = biometricEnabled,
onCheckedChange = { scope.launch { viewModel.setBiometricEnabled(
)
}
)
HorizontalDivider()
Text(
"Auto-Import",
style = MaterialTheme.typography.titleMedium,
modifier = Modifier.padding(16.dp)
)
ListItem(
headlineContent = { Text("SMS Auto-Parse") },
supportingContent = { Text("Automatically detect transactions from SMS")
trailingContent = {
Switch(
checked = smsAutoParseEnabled,
onCheckedChange = { enabled ->
if (enabled) {
val hasPermissions = ContextCompat.checkSelfPermission(
context,
Manifest.permission.RECEIVE_SMS
) == PackageManager.PERMISSION_GRANTED
if (hasPermissions) {
scope.launch { viewModel.setSmsAutoParseEnabled(true)
} else {
smsPermissionLauncher.launch(
arrayOf(
Manifest.permission.RECEIVE_SMS,
Manifest.permission.READ_SMS
)
)
}
} else {
scope.launch { viewModel.setSmsAutoParseEnabled(false) }
}
}
)
}
)
HorizontalDivider()
Text(
"Data Management",
style = MaterialTheme.typography.titleMedium,
modifier = Modifier.padding(16.dp)
)
ListItem(
headlineContent = { Text("Export to CSV") },
trailingContent = {
TextButton(onClick = { exportCsvLauncher.launch("kharcha_export.csv")
Text("Export")
}
}
)
ListItem(
headlineContent = { Text("Export to JSON") },
trailingContent = {
TextButton(onClick = { exportJsonLauncher.launch("kharcha_backup.json
Text("Export")
}
}
)
ListItem(
headlineContent = { Text("Export to Excel") },
trailingContent = {
TextButton(onClick = { exportXlsxLauncher.launch("kharcha_export.xlsx
Text("Export")
}
}
)
ListItem(
headlineContent = { Text("Import Data") },
supportingContent = { Text("Import from CSV, JSON, or Excel") },
trailingContent = {
TextButton(onClick = { importLauncher.launch("*/*") }) {
Text("Import")
}
}
)
}
}
if (showCurrencyDialog) {
var tempCurrency by remember { mutableStateOf(currency) }
AlertDialog(
onDismissRequest = { showCurrencyDialog = false },
title = { Text("Set Currency") },
text = {
OutlinedTextField(
value = tempCurrency,
onValueChange = { tempCurrency = it },
label = { Text("Currency Code") }
)
},
confirmButton = {
TextButton(onClick = {
scope.launch {
viewModel.setCurrency(tempCurrency)
showCurrencyDialog = false
}
}) {
Text("Save")
}
},
dismissButton = {
TextButton(onClick = { showCurrencyDialog = false }) {
Text("Cancel")
}
}
)
}
if (showSetPinDialog) {
var pin by remember { mutableStateOf("") }
var confirmPin by remember { mutableStateOf("") }
var error by remember { mutableStateOf("") }
AlertDialog(
onDismissRequest = { showSetPinDialog = false },
title = { Text("Set PIN") },
text = {
Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
OutlinedTextField(
value = pin,
onValueChange = {
if (it.length <= 4 && it.all { char -> char.isDigit() }) {
pin = it
error = ""
}
},
label = { Text("4-digit PIN") },
isError = error.isNotEmpty()
)
OutlinedTextField(
value = confirmPin,
onValueChange = {
if (it.length <= 4 && it.all { char -> char.isDigit() }) {
confirmPin = it
error = ""
}
},
label = { Text("Confirm PIN") },
isError = error.isNotEmpty()
)
if (error.isNotEmpty()) {
Text(error, color = MaterialTheme.colorScheme.error, style = Mate
}
}
},
confirmButton = {
TextButton(onClick = {
when {
pin.length != 4 -> error = "PIN must be 4 digits"
pin != confirmPin -> error = "PINs do not match"
else -> {
scope.launch {
viewModel.setPin(pin)
showSetPinDialog = false
}
}
}
}) {
Text("Save")
}
},
dismissButton = {
TextButton(onClick = { showSetPinDialog = false }) {
Text("Cancel")
}
}
)
}
}
