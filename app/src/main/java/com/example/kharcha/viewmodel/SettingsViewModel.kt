package com.example.kharcha.viewmodel

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.kharcha.utils.ExportImportUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * ViewModel for managing app settings and preferences.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val exportImportUtils: ExportImportUtils
) : ViewModel() {

    companion object {
        private val CURRENCY_KEY = stringPreferencesKey("currency")
        private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
        private val PIN_ENABLED_KEY = booleanPreferencesKey("pin_enabled")
        private const val PIN_PREFS_NAME = "pin_preferences"
        private const val PIN_KEY = "user_pin"
    }

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val encryptedPrefs = EncryptedSharedPreferences.create(
        context,
        PIN_PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    val currency: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[CURRENCY_KEY] ?: "₹"
    }

    val darkMode: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[DARK_MODE_KEY] ?: false
    }

    val pinEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PIN_ENABLED_KEY] ?: false
    }

    fun setCurrency(currency: String) {
        viewModelScope.launch {
            context.dataStore.edit { preferences ->
                preferences[CURRENCY_KEY] = currency
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            context.dataStore.edit { preferences ->
                preferences[DARK_MODE_KEY] = enabled
            }
        }
    }

    fun setPinEnabled(enabled: Boolean) {
        viewModelScope.launch {
            context.dataStore.edit { preferences ->
                preferences[PIN_ENABLED_KEY] = enabled
            }
        }
    }

    fun setPin(pin: String) {
        encryptedPrefs.edit().putString(PIN_KEY, pin).apply()
        setPinEnabled(true)
    }

    fun verifyPin(pin: String): Boolean {
        val savedPin = encryptedPrefs.getString(PIN_KEY, null)
        return savedPin == pin
    }

    fun removePin() {
        encryptedPrefs.edit().remove(PIN_KEY).apply()
        setPinEnabled(false)
    }

    fun export(uri: Uri, format: String) {
        viewModelScope.launch {
            exportImportUtils.export(uri, format)
        }
    }

    fun import(uri: Uri) {
        viewModelScope.launch {
            exportImportUtils.import(uri)
        }
    }
}
