package com.kharcha.app.ui.screens
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.kharcha.app.viewmodel.VoiceInputViewModel
import kotlinx.coroutines.launch
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceInputScreen(
navController: NavController,
viewModel: VoiceInputViewModel = hiltViewModel()
) {
val context = LocalContext.current
val scope = rememberCoroutineScope()
var hasAudioPermission by remember {
mutableStateOf(
ContextCompat.checkSelfPermission(
context,
Manifest.permission.RECORD_AUDIO
) == PackageManager.PERMISSION_GRANTED
)
}
val permissionLauncher = rememberLauncherForActivityResult(
ActivityResultContracts.RequestPermission()
) { isGranted ->
hasAudioPermission = isGranted
}
val speechLauncher = rememberLauncherForActivityResult(
ActivityResultContracts.StartActivityForResult()
) { result ->
result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull
scope.launch {
viewModel.parseVoiceInput(text)
}
}
}
val voiceData by viewModel.voiceTransactionData.collectAsState()
Scaffold(
topBar = {
TopAppBar(
title = { Text("Voice Input") },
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
.padding(16.dp),
horizontalAlignment = Alignment.CenterHorizontally,
verticalArrangement = Arrangement.Center
) {
if (!hasAudioPermission) {
Text("Microphone permission required")
Button(onClick = { permissionLauncher.launch(Manifest.permission.RECORD_A
Text("Grant Permission")
}
} else {
Text("Voice input feature", style = MaterialTheme.typography.titleLarge)
Spacer(modifier = Modifier.height(16.dp))
voiceData?.let { data ->
Card(modifier = Modifier.fillMaxWidth()) {
Column(modifier = Modifier.padding(16.dp)) {
Text("Parsed Data:", style = MaterialTheme.typography.titleMe
Spacer(modifier = Modifier.height(8.dp))
Text("Type: ${data.type}")
data.amount?.let { Text("Amount: ₹$it") }
Text("Category: ${data.category}")
Text("Note: ${data.note}")
}
}
Spacer(modifier = Modifier.height(16.dp))
Button(
onClick = {
scope.launch {
viewModel.saveTransaction()
navController.popBackStack()
}
},
modifier = Modifier.fillMaxWidth()
) {
Text("Save Transaction")
}
} ?: run {
Text("Tap the microphone to speak")
}
Spacer(modifier = Modifier.height(32.dp))
FloatingActionButton(
onClick = {
val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).app
putExtra(
RecognizerIntent.EXTRA_LANGUAGE_MODEL,
RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
)
putExtra(RecognizerIntent.EXTRA_PROMPT, "Say your transaction
}
speechLauncher.launch(intent)
}
) {
Icon(Icons.Default.Mic, "Start Voice Input")
}
}
}
}
