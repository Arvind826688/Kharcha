package com.kharcha.app.security

import com.kharcha.app.data.datastore.SettingsDataStore
import kotlinx.coroutines.flow.first
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PinManager @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) {
    companion object {
        private const val ITERATIONS = 10000
        private const val KEY_LENGTH = 256
    }

    suspend fun setPin(pin: String) {
        val salt = generateSalt()
        val hash = hashPin(pin, salt)
        settingsDataStore.setPinCredentials(hash, salt)
    }

    suspend fun verifyPin(pin: String): Boolean {
        val storedHash = settingsDataStore.pinHash.first() ?: return false
        val salt = settingsDataStore.pinSalt.first() ?: return false
        val hash = hashPin(pin, salt)
        return hash == storedHash
    }

    suspend fun isPinSet(): Boolean {
        return settingsDataStore.pinHash.first() != null
    }

    suspend fun clearPin() {
        settingsDataStore.clearPin()
    }

    private fun hashPin(pin: String, salt: String): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt.toByteArray(), ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        return hash.joinToString("") { "%02x".format(it) }
    }

    private fun generateSalt(): String {
        val random = SecureRandom()
        val salt = ByteArray(16)
        random.nextBytes(salt)
        return salt.joinToString("") { "%02x".format(it) }
    }
}