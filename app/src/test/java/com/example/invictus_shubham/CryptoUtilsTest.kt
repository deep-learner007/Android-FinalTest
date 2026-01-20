package com.example.invictus_shubham

import com.example.invictus_shubham.util.CryptoUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CryptoUtilsTest {
    @Test
    fun verifyPasswordMatches() {
        val salt = CryptoUtils.generateSalt()
        val password = "TestPassword123!"
        val hash = CryptoUtils.hashPassword(password, salt)
        assertTrue(CryptoUtils.verifyPassword(password, salt, hash))
        assertFalse(CryptoUtils.verifyPassword("WrongPassword", salt, hash))
    }
}
