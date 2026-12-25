package com.example.util

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Utility for salted SHA-256 password hashing and constant-time verification.
 * Stored format: "sha256$<saltBase64>$<hashBase64>"
 */
object PasswordHasher {
    private const val PREFIX = "sha256"
    private const val SALT_BYTES = 16
    private val secureRandom = SecureRandom()

    fun isHashed(stored: String): Boolean {
        return stored.startsWith("$PREFIX$") && stored.split("$").size == 3
    }

    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        val digest = sha256(salt, password)
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(digest, Base64.NO_WRAP)
        return "$PREFIX$$saltB64$$hashB64"
    }

    fun verify(password: String, stored: String): Boolean {
        if (password.isBlank() || stored.isBlank()) return false
        return if (isHashed(stored)) {
            val parts = stored.split("$")
            if (parts.size != 3) return false
            try {
                val salt = Base64.decode(parts[1], Base64.NO_WRAP)
                val expectedHash = Base64.decode(parts[2], Base64.NO_WRAP)
                val actualHash = sha256(salt, password)
                MessageDigest.isEqual(actualHash, expectedHash)
            } catch (_: Exception) {
                false
            }
        } else {
            // Constant-time compare for legacy plaintext entries before migrating to hash
            MessageDigest.isEqual(
                password.toByteArray(Charsets.UTF_8),
                stored.toByteArray(Charsets.UTF_8)
            )
        }
    }

    private fun sha256(salt: ByteArray, password: String): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        md.update(password.toByteArray(Charsets.UTF_8))
        return md.digest()
    }
}
