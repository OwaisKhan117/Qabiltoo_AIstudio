package com.example.qabiltoo.data

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PasswordStrength(
    val score: Int,
    val label: String,
    val progress: Float,
    val hasMinLength: Boolean,
    val hasUpper: Boolean,
    val hasLower: Boolean,
    val hasDigit: Boolean,
    val hasSymbol: Boolean,
)

data class HashedPasswordPayload(
    val encodedHash: String,
    val algorithm: String = ALGORITHM,
) {
    companion object {
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
    }
}

/**
 * Cryptographic password generation, strength scoring, and salted PBKDF2-HMAC-SHA256 hashing.
 * Plaintext passwords are never stored, logged, or emailed.
 */
object PasswordSecurityHelper {
    private const val UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    private const val LOWER = "abcdefghijkmnopqrstuvwxyz"
    private const val DIGITS = "23456789"
    private const val SYMBOLS = "!@#\$%^&*()-_=+[]{}?"
    private const val ALL_CHARS = UPPER + LOWER + DIGITS + SYMBOLS

    private const val PBKDF2_ITERATIONS = 120_000
    private const val SALT_BYTES = 16
    private const val KEY_BITS = 256
    private const val HASH_PREFIX = "\$pbkdf2-sha256\$"

    private val secureRandom = SecureRandom()

    fun generateSecurePassword(length: Int = 16): String {
        val targetLength = length.coerceAtLeast(16)
        val chars = CharArray(targetLength)
        chars[0] = UPPER[secureRandom.nextInt(UPPER.length)]
        chars[1] = LOWER[secureRandom.nextInt(LOWER.length)]
        chars[2] = DIGITS[secureRandom.nextInt(DIGITS.length)]
        chars[3] = SYMBOLS[secureRandom.nextInt(SYMBOLS.length)]
        for (i in 4 until targetLength) {
            chars[i] = ALL_CHARS[secureRandom.nextInt(ALL_CHARS.length)]
        }
        // Fisher-Yates shuffle using SecureRandom
        for (i in targetLength - 1 downTo 1) {
            val j = secureRandom.nextInt(i + 1)
            val tmp = chars[i]
            chars[i] = chars[j]
            chars[j] = tmp
        }
        return String(chars)
    }

    fun evaluatePasswordStrength(password: String): PasswordStrength {
        val hasMinLength = password.length >= 12
        val hasUpper = password.any { it.isUpperCase() }
        val hasLower = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }

        val criteriaCount = listOf(hasMinLength, hasUpper, hasLower, hasDigit, hasSymbol).count { it }
        val score = when {
            password.isEmpty() -> 0
            password.length < 8 || criteriaCount <= 1 -> 1
            criteriaCount == 2 || (criteriaCount == 3 && !hasMinLength) -> 2
            criteriaCount in 3..4 -> 3
            else -> 4
        }
        val label = when (score) {
            0 -> "Enter a password"
            1 -> "Weak"
            2 -> "Fair"
            3 -> "Strong"
            else -> "Very Strong"
        }
        return PasswordStrength(
            score = score,
            label = label,
            progress = score / 4f,
            hasMinLength = hasMinLength,
            hasUpper = hasUpper,
            hasLower = hasLower,
            hasDigit = hasDigit,
            hasSymbol = hasSymbol,
        )
    }

    fun hashPassword(password: String): HashedPasswordPayload {
        require(password.length >= 8) { "Password must be at least 8 characters." }
        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val derived = pbkdf2(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_BITS)
        val encoded = "$HASH_PREFIX$PBKDF2_ITERATIONS\$${salt.toHex()}\$${derived.toHex()}"
        return HashedPasswordPayload(encodedHash = encoded)
    }

    fun verifyPassword(password: String, encodedHash: String): Boolean {
        if (!encodedHash.startsWith(HASH_PREFIX)) return false
        val parts = encodedHash.removePrefix(HASH_PREFIX).split('$')
        if (parts.size != 3) return false
        val iterations = parts[0].toIntOrNull() ?: return false
        val salt = parts[1].hexToBytesOrNull() ?: return false
        val expected = parts[2].hexToBytesOrNull() ?: return false
        val actual = pbkdf2(password.toCharArray(), salt, iterations, expected.size * 8)
        return MessageDigest.isEqual(expected, actual)
    }

    private fun pbkdf2(
        passwordChars: CharArray,
        salt: ByteArray,
        iterations: Int,
        keyBits: Int,
    ): ByteArray {
        val spec = PBEKeySpec(passwordChars, salt, iterations, keyBits)
        return try {
            SecretKeyFactory.getInstance(HashedPasswordPayload.ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.hexToBytesOrNull(): ByteArray? {
        if (length % 2 != 0) return null
        return try {
            ByteArray(length / 2) { idx ->
                substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
            }
        } catch (_: NumberFormatException) {
            null
        }
    }
}
