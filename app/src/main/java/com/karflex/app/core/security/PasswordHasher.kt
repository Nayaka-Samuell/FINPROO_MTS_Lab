package com.karflex.app.core.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.security.spec.InvalidKeySpecException
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * PBKDF2-HMAC-SHA256 password hashing (ADR-005), using only the platform's javax.crypto.
 * Stored format: `pbkdf2$<iterations>$<saltBase64>$<hashBase64>`.
 * Slow by design: call from a background thread.
 */
object PasswordHasher {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val SCHEME = "pbkdf2"
    private const val SEPARATOR = "$"
    private const val ITERATIONS = 120_000
    private const val SALT_BYTES = 16
    private const val HASH_BYTES = 32

    // Upper bound when reading a stored hash, so a tampered row cannot force a huge computation.
    private const val MAX_ITERATIONS = 1_000_000

    private val random = SecureRandom()

    fun hash(password: CharArray): String {
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val hash = derive(password, salt, ITERATIONS, HASH_BYTES)
        val encoder = Base64.getEncoder()
        return listOf(SCHEME, ITERATIONS.toString(), encoder.encodeToString(salt), encoder.encodeToString(hash))
            .joinToString(SEPARATOR)
    }

    /** Returns false (never throws) for a wrong password or a malformed stored value. */
    fun verify(
        password: CharArray,
        stored: String,
    ): Boolean {
        val parts = stored.split(SEPARATOR)
        if (parts.size != 4 || parts[0] != SCHEME) return false
        val iterations = parts[1].toIntOrNull() ?: return false
        if (iterations !in 1..MAX_ITERATIONS) return false
        val decoder = Base64.getDecoder()
        val salt: ByteArray
        val expected: ByteArray
        try {
            salt = decoder.decode(parts[2])
            expected = decoder.decode(parts[3])
        } catch (_: IllegalArgumentException) {
            return false
        }
        if (salt.isEmpty() || expected.isEmpty()) return false
        val actual =
            try {
                derive(password, salt, iterations, expected.size)
            } catch (_: InvalidKeySpecException) {
                return false
            }
        return MessageDigest.isEqual(expected, actual)
    }

    private fun derive(
        password: CharArray,
        salt: ByteArray,
        iterations: Int,
        lengthBytes: Int,
    ): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, lengthBytes * 8)
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
