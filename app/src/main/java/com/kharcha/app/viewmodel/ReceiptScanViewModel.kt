package com.kharcha.app.viewmodel
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kharcha.app.ocr.ReceiptData
import com.kharcha.app.ocr.ReceiptScanner
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
@HiltViewModel
class ReceiptScanViewModel @Inject constructor(
private val receiptScanner: ReceiptScanner
) : ViewModel() {
private val _receiptData = MutableStateFlow<ReceiptData?>(null)
val receiptData: StateFlow<ReceiptData?> = _receiptData.asStateFlow()
private val _isScanning = MutableStateFlow(false)
val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()
fun scanReceipt(bitmap: Bitmap) {
viewModelScope.launch {
_isScanning.value = true
try {
val data = receiptScanner.scanReceipt(bitmap)
_receiptData.value = data
} finally {
_isScanning.value = false
}
}
}
fun scanMockReceipt() {
viewModelScope.launch {
_isScanning.value = true
kotlinx.coroutines.delay(1000)
_receiptData.value = ReceiptData(
amount = 450.50,
date = LocalDate.now(),
merchant = "Sample Store",
rawText = "Mock receipt scan"
)
_isScanning.value = false
}
}
}
