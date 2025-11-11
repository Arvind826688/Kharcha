package com.kharcha.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kharcha.app.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch
@Composable
fun PinLockScreen(
onUnlocked: () -> Unit,
viewModel: SettingsViewModel = hiltViewModel()
) {
var pin by remember { mutableStateOf("") }
var error by remember { mutableStateOf(false) }
val scope = rememberCoroutineScope()
Box(
modifier = Modifier.fillMaxSize(),
contentAlignment = Alignment.Center
) {
Column(
horizontalAlignment = Alignment.CenterHorizontally,
verticalArrangement = Arrangement.spacedBy(16.dp),
modifier = Modifier.padding(32.dp)
) {
Text("Enter PIN", style = MaterialTheme.typography.headlineMedium)
OutlinedTextField(
value = pin,
onValueChange = {
if (it.length <= 4 && it.all { char -> char.isDigit() }) {
pin = it
error = false
if (it.length == 4) {
scope.launch {
val valid = viewModel.verifyPin(it)
if (valid) {
onUnlocked()
} else {
error = true
pin = ""
}
}
}
}
},
label = { Text("PIN") },
visualTransformation = PasswordVisualTransformation(),
keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassw
isError = error,
supportingText = {
if (error) {
Text("Incorrect PIN", color = MaterialTheme.colorScheme.error)
}
}
)
}
}
}
