package com.example.invictus_shubham.util

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.math.min

object CryptoUtils {
    private const val ITERATIONS = 120000
    private const val KEY_LENGTH = 256

    fun generateSalt(): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return salt.toHex()
    }

    fun hashPassword(password: String, saltHex: String): String {
        val salt = saltHex.hexToBytes()
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded.toHex()
    }

    fun verifyPassword(password: String, saltHex: String, expectedHash: String): Boolean {
        val actualHash = hashPassword(password, saltHex)
        return constantTimeEquals(actualHash, expectedHash)
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        val minLength = min(a.length, b.length)
        var diff = a.length xor b.length
        for (i in 0 until minLength) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.hexToBytes(): ByteArray {
        val result = ByteArray(length / 2)
        for (i in indices step 2) {
            val byte = substring(i, i + 2).toInt(16).toByte()
            result[i / 2] = byte
        }
        return result
    }
}
