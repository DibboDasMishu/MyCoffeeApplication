package com.example.mycoffeeapplication.utils

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

fun hashPassword(password: String, salt: ByteArray? = null): Pair<String, String> {
    val actualSalt = salt ?: ByteArray(16).apply { SecureRandom().nextBytes(this) }
    val spec = PBEKeySpec(password.toCharArray(), actualSalt, 65536, 256)
    val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
    val hash = factory.generateSecret(spec).encoded
    return Pair(Base64.encodeToString(hash, Base64.NO_WRAP), Base64.encodeToString(actualSalt, Base64.NO_WRAP))
}

fun verifyPassword(password: String, storedHash: String, storedSalt: String): Boolean {
    try {
        val salt = Base64.decode(storedSalt, Base64.NO_WRAP)
        val spec = PBEKeySpec(password.toCharArray(), salt, 65536, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        return Base64.encodeToString(hash, Base64.NO_WRAP) == storedHash
    } catch (e: Exception) {
        return false
    }
}
