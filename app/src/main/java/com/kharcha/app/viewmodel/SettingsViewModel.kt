package com.kharcha.app.viewmodel
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kharcha.app.data.datastore.SettingsDataStore
import com.kharcha.app.importexport.ExportManager
import com.kharcha.app.importexport.ImportManager
import com.kharcha.app.security.PinManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class SettingsViewModel @Inject constructor(
private val settingsDataStore: SettingsDataStore,
private val pinManager: PinManager,
private val exportManager: ExportManager,
private val importManager: ImportManager
) : ViewModel() {
val currency: Flow<String> = settingsDataStore.currency
val biometricEnabled: Flow<Boolean> = settingsDataStore.biometricEnabled
val smsAutoParseEnabled: Flow<Boolean> = settingsDataStore.smsAutoParseEnabled
val isPinSet: Flow<Boolean> = settingsDataStore.pinHash.map { it != null }
fun setCurrency(currency: String) {
viewModelScope.launch {
settingsDataStore.setCurrency(currency)
}
}
fun setBiometricEnabled(enabled: Boolean) {
viewModelScope.launch {
settingsDataStore.setBiometricEnabled(enabled)
}
}
fun setSmsAutoParseEnabled(enabled: Boolean) {
viewModelScope.launch {
settingsDataStore.setSmsAutoParseEnabled(enabled)
}
}
fun setPin(pin: String) {
viewModelScope.launch {
pinManager.setPin(pin)
}
}
suspend fun verifyPin(pin: String): Boolean {
return pinManager.verifyPin(pin)
}
suspend fun exportToCsv(uri: Uri) {
exportManager.exportToCsv(uri)
}
suspend fun exportToJson(uri: Uri) {
exportManager.exportToJson(uri)
}
suspend fun exportToXlsx(uri: Uri) {
exportManager.exportToXlsx(uri)
}
suspend fun importData(uri: Uri) {
val mimeType = uri.toString()
when {
mimeType.endsWith(".csv") -> importManager.importFromCsv(uri)
mimeType.endsWith(".json") -> importManager.importFromJson(uri)
mimeType.endsWith(".xlsx") -> importManager.importFromXlsx(uri)
else -> {
// Try JSON as fallback
importManager.importFromJson(uri)
}
}
}
}