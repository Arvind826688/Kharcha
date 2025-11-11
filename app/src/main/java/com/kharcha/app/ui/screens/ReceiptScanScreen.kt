package com.kharcha.app.ui.screens
import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.kharcha.app.viewmodel.ReceiptScanViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.Executor
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptScanScreen(
navController: NavController,
viewModel: ReceiptScanViewModel = hiltViewModel()
) {
val context = LocalContext.current
val scope = rememberCoroutineScope()
var hasCameraPermission by remember {
mutableStateOf(
ContextCompat.checkSelfPermission(
context,
Manifest.permission.CAMERA
) == PackageManager.PERMISSION_GRANTED
)
}
val permissionLauncher = rememberLauncherForActivityResult(
ActivityResultContracts.RequestPermission()
) { isGranted ->
hasCameraPermission = isGranted
}
val receiptData by viewModel.receiptData.collectAsState()
val isScanning by viewModel.isScanning.collectAsState()
LaunchedEffect(Unit) {
if (!hasCameraPermission) {
permissionLauncher.launch(Manifest.permission.CAMERA)
}
}
Scaffold(
topBar = {
TopAppBar(
title = { Text("Scan Receipt") },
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
if (!hasCameraPermission) {
Text("Camera permission required")
Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA)
Text("Grant Permission")
}
} else {
Text("Receipt scanning feature", style = MaterialTheme.typography.titleLa
Spacer(modifier = Modifier.height(16.dp))
if (isScanning) {
CircularProgressIndicator()
} else {
receiptData?.let { data ->
Card(modifier = Modifier.fillMaxWidth()) {
Column(modifier = Modifier.padding(16.dp)) {
Text("Scanned Data:", style = MaterialTheme.typography.ti
Spacer(modifier = Modifier.height(8.dp))
data.amount?.let { Text("Amount: ₹$it") }
data.date?.let { Text("Date: $it") }
data.merchant?.let { Text("Merchant: $it") }
}
}
} ?: run {
Text("Point camera at receipt and tap capture")
}
}
Spacer(modifier = Modifier.height(32.dp))
Button(
onClick = {
// Mock scan for now - in real implementation, capture from camer
scope.launch {
viewModel.scanMockReceipt()
}
},
enabled = !isScanning
) {
Icon(Icons.Default.Camera, null)
Spacer(modifier = Modifier.width(8.dp))
Text("Capture (Mock)")
}
}
}
}
