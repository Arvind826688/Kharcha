package com.example.kharcha.ui.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.kharcha.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

/**
 * Settings screen for app preferences and data management.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currency by viewModel.currency.collectAsState(initial = "₹")
    val darkMode by viewModel.darkMode.collectAsState(initial = false)
    val pinEnabled by viewModel.pinEnabled.collectAsState(initial = false)

    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let { viewModel.export(it, "csv") }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { viewModel.export(it, "json") }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.import(it) }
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
            // Currency Setting
            ListItem(
                headlineContent = { Text("Currency") },
                supportingContent = { Text(currency) },
                modifier = Modifier.fillMaxWidth(),
                trailingContent = {
                    TextButton(onClick = { showCurrencyDialog = true }) {
                        Text("Change")
                    }
                }
            )

            Divider()

            // Dark Mode Toggle
            ListItem(
                headlineContent = { Text("Dark Mode") },
                trailingContent = {
                    Switch(
                        checked = darkMode,
                        onCheckedChange = { viewModel.setDarkMode(it) }
                    )
                }
            )

            Divider()

            // PIN Lock
            ListItem(
                headlineContent = { Text("PIN Lock") },
                supportingContent = { Text(if (pinEnabled) "Enabled" else "Disabled") },
                trailingContent = {
                    TextButton(onClick = { showPinDialog = true }) {
                        Text(if (pinEnabled) "Change" else "Enable")
                    }
                }
            )

            Divider()

            // Export/Import Section
            Text(
                "Data Management",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp)
            )

            ListItem(
                headlineContent = { Text("Export to CSV") },
                supportingContent = { Text("Export all transactions as CSV file") },
                trailingContent = {
                    TextButton(onClick = { exportCsvLauncher.launch("kharcha_transactions.csv") }) {
                        Text("Export")
                    }
                }
            )

            Divider()

            ListItem(
                headlineContent = { Text("Export Backup (JSON)") },
                supportingContent = { Text("Full backup including categories") },
                trailingContent = {
                    TextButton(onClick = { exportJsonLauncher.launch("kharcha_backup.json") }) {
                        Text("Export")
                    }
                }
            )

            Divider()

            ListItem(
                headlineContent = { Text("Import Data") },
                supportingContent = { Text("Import from CSV or JSON backup") },
                trailingContent = {
                    TextButton(onClick = { importLauncher.launch("*/*") }) {
                        Text("Import")
                    }
                }
            )
        }
    }

    // Currency Dialog
    if (showCurrencyDialog) {
        var tempCurrency by remember { mutableStateOf(currency) }
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Set Currency") },
            text = {
                OutlinedTextField(
                    value = tempCurrency,
                    onValueChange = { tempCurrency = it },
                    label = { Text("Currency Symbol") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setCurrency(tempCurrency)
                    showCurrencyDialog = false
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

    // PIN Dialog
    if (showPinDialog) {
        navController.navigate("pin_lock")
        showPinDialog = false
    }
}
