package com.kharcha.app

import com.kharcha.app.util.SecurityUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityUtilsTest {

    @Test
    fun testHashAndVerifyPin() {
        val pin = "1234"
        val hash = SecurityUtils.hashPin(pin)

        assertTrue(SecurityUtils.verifyPin(pin, hash))
        assertFalse(SecurityUtils.verifyPin("4321", hash))
    }

    @Test
    fun testDifferentPinsDifferentHashes() {
        val pin1 = "1234"
        val pin2 = "1234"

        val hash1 = SecurityUtils.hashPin(pin1)
        val hash2 = SecurityUtils.hashPin(pin2)

        // Salts are random, so hashes should differ
        assertTrue(hash1 != hash2)

        // But both should verify correctly
        assertTrue(SecurityUtils.verifyPin(pin1, hash1))
        assertTrue(SecurityUtils.verifyPin(pin2, hash2))
    }
}
