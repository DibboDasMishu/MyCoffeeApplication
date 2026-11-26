package com.example.mycoffeeapplication.data.repository

import java.security.MessageDigest
import java.security.SecureRandom

class PaymentOtpRepository {
    private var hashedOtp: String? = null
    private var expiresAt = 0L
    private var wrongAttempts = 0
    private val maxWrongAttempts = 3
    private val validityDurationMs = 5 * 60 * 1000L

    fun generateAndStoreCode(): String {
        val code = (SecureRandom().nextInt(900000) + 100000).toString()
        hashedOtp = hashString(code)
        expiresAt = System.currentTimeMillis() + validityDurationMs
        wrongAttempts = 0
        return code
    }

    sealed class VerifyResult {
        object Success : VerifyResult()
        object Expired : VerifyResult()
        object TooManyAttempts : VerifyResult()
        data class WrongCode(val attemptsLeft: Int) : VerifyResult()
    }

    fun verify(input: String): VerifyResult {
        val currentHash = hashedOtp ?: return VerifyResult.Expired

        if (System.currentTimeMillis() > expiresAt) {
            return VerifyResult.Expired
        }

        if (wrongAttempts >= maxWrongAttempts) {
            return VerifyResult.TooManyAttempts
        }

        val inputHash = hashString(input)
        if (inputHash == currentHash) {
            return VerifyResult.Success
        } else {
            wrongAttempts++
            val attemptsLeft = maxWrongAttempts - wrongAttempts
            if (attemptsLeft <= 0 || wrongAttempts >= maxWrongAttempts) {
                return VerifyResult.TooManyAttempts
            } else {
                return VerifyResult.WrongCode(attemptsLeft)
            }
        }
    }

    fun clear() {
        hashedOtp = null
        expiresAt = 0L
        wrongAttempts = 0
    }

    private fun hashString(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
