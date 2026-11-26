// Manages OTP generation and EmailJS network requests for email verification.
package com.example.mycoffeeapplication.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.SecureRandom

object OtpManager {
    private const val SERVICE_ID = "service_iv05cnn"
    private const val TEMPLATE_ID = "template_pr4wur2"
    private const val PAYMENT_TEMPLATE_ID = "template_l5dtwmp"
    private const val PUBLIC_KEY = "G8B45cHA7e2KRVJcR"
    private const val PRIVATE_KEY = ""

    private const val OTP_VALID_MS = 5 * 60 * 1000L

    private var currentOtp: String? = null
    private var expiresAt = 0L

    val isConfigured: Boolean
        get() = SERVICE_ID.isNotBlank() &&
                TEMPLATE_ID.isNotBlank() &&
                PUBLIC_KEY.isNotBlank()

    suspend fun sendOtp(email: String, name: String): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            val otp = (SecureRandom().nextInt(900000) + 100000).toString()
            currentOtp = otp
            expiresAt = System.currentTimeMillis() + OTP_VALID_MS

            try {
                val body = JSONObject().apply {
                    put("service_id", SERVICE_ID)
                    put("template_id", TEMPLATE_ID)
                    put("user_id", PUBLIC_KEY)
                    if (PRIVATE_KEY.isNotBlank()) {
                        put("accessToken", PRIVATE_KEY)
                    }
                    put("template_params", JSONObject().apply {
                        put("to_email", email)
                        put("user_email", email)
                        put("email", email)
                        put("reply_to", email)
                        put("to_name", name)
                        put("otp", otp)
                    })
                }

                val conn = (URL("https://api.emailjs.com/api/v1.0/email/send")
                    .openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                    doOutput = true
                    doInput = true
                    connectTimeout = 15000
                    readTimeout = 15000
                }

                conn.outputStream.use { it.write(body.toString().toByteArray()) }
                val responseCode = conn.responseCode

                if (responseCode == 200) {
                    val responseText = conn.inputStream?.bufferedReader()?.use { it.readText() } ?: "OK"
                    conn.disconnect()
                    android.util.Log.d("OtpManager", "EmailJS Success: $responseText")
                    Pair(true, "SUCCESS")
                } else {
                    val errorResponse = conn.errorStream?.bufferedReader()?.use { it.readText() } ?: "HTTP $responseCode"
                    conn.disconnect()
                    android.util.Log.e("OtpManager", "EmailJS Error ($responseCode): $errorResponse")
                    Pair(false, "EmailJS HTTP $responseCode: $errorResponse")
                }
            } catch (e: Exception) {
                android.util.Log.e("OtpManager", "Failed to send OTP", e)
                Pair(false, e.localizedMessage ?: "Network Connection Error")
            }
        }

    suspend fun sendPaymentOtp(toEmail: String, toName: String, code: String, amount: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val body = JSONObject().apply {
                    put("service_id", SERVICE_ID)
                    put("template_id", PAYMENT_TEMPLATE_ID)
                    put("user_id", PUBLIC_KEY)
                    if (PRIVATE_KEY.isNotBlank()) {
                        put("accessToken", PRIVATE_KEY)
                    }
                    put("template_params", JSONObject().apply {
                        put("to_email", toEmail)
                        put("to_name", toName)
                        put("otp", code)
                        put("amount", amount)
                    })
                }

                val conn = (URL("https://api.emailjs.com/api/v1.0/email/send")
                    .openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                    doOutput = true
                    doInput = true
                    connectTimeout = 15000
                    readTimeout = 15000
                }

                conn.outputStream.use { it.write(body.toString().toByteArray()) }
                val responseCode = conn.responseCode

                if (responseCode in 200..299) {
                    conn.inputStream?.close()
                    conn.disconnect()
                    Result.success(Unit)
                } else {
                    conn.disconnect()
                    android.util.Log.e("PaymentOtp", "HTTP status: $responseCode")
                    Result.failure(Exception("HTTP status: $responseCode"))
                }
            } catch (e: Exception) {
                android.util.Log.e("PaymentOtp", "HTTP status: ${e.message}")
                Result.failure(e)
            }
        }

    fun verify(input: String): Boolean {
        val otp = currentOtp ?: return false
        if (System.currentTimeMillis() > expiresAt) return false
        return input == otp
    }

    fun clear() {
        currentOtp = null
        expiresAt = 0L
    }
}
