package com.example.mycoffeeapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycoffeeapplication.data.local.AppDatabase
import com.example.mycoffeeapplication.data.local.OtpManager
import com.example.mycoffeeapplication.data.repository.PaymentOtpRepository
import com.example.mycoffeeapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

const val PAYMENT_RESEND_SECONDS = 60

class PaymentOtpViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)
    private val otpRepository = PaymentOtpRepository()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _otpInput = MutableStateFlow("")
    val otpInput: StateFlow<String> = _otpInput.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _codeSent = MutableStateFlow(false)
    val codeSent: StateFlow<Boolean> = _codeSent.asStateFlow()

    private val _verified = MutableStateFlow(false)
    val verified: StateFlow<Boolean> = _verified.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _resendSeconds = MutableStateFlow(0)
    val resendSeconds: StateFlow<Int> = _resendSeconds.asStateFlow()

    private var hasSentCode = false

    init {
        loadUserEmail()
    }

    fun loadUserEmail() {
        viewModelScope.launch {
            var savedEmail = userRepository.getSavedEmail().trim().lowercase()
            if (savedEmail.isBlank()) {
                val db = AppDatabase.getDatabase(getApplication())
                val users = db.userDao().getAllUsers()
                if (users.isNotEmpty()) {
                    savedEmail = users.last().email.trim().lowercase()
                }
            }
            if (_email.value.isBlank()) {
                _email.value = savedEmail
            }
            val savedName = userRepository.getSavedName()
            _name.value = if (savedName.isNotBlank() && savedName != "Coffee Lover") {
                savedName
            } else if (savedEmail.contains("@")) {
                savedEmail.substringBefore("@")
            } else {
                "Valued Customer"
            }
        }
    }

    fun setEmail(email: String) {
        _email.value = email.trim().lowercase()
        _errorMessage.value = null
    }

    fun setOtpInput(input: String) {
        _otpInput.value = input
        _errorMessage.value = null
    }

    fun sendCode(amountFormatted: String) {
        if (_isSending.value || (_codeSent.value && hasSentCode)) return

        val currentEmail = _email.value.trim().lowercase()
        if (currentEmail.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(currentEmail).matches()) {
            _errorMessage.value = "Enter your email to receive the code"
            return
        }

        _isSending.value = true
        _errorMessage.value = "Sending code..."

        viewModelScope.launch {
            val currentName = _name.value.ifBlank {
                if (currentEmail.contains("@")) currentEmail.substringBefore("@") else "Valued Customer"
            }

            val code = otpRepository.generateAndStoreCode()
            val result = OtpManager.sendPaymentOtp(currentEmail, currentName, code, amountFormatted)

            _isSending.value = false
            if (result.isSuccess) {
                _codeSent.value = true
                hasSentCode = true
                _errorMessage.value = "Code sent"
                startResendCountdown()
            } else {
                _errorMessage.value = "Could not send the code. Check your internet and try again."
            }
        }
    }

    private var countdownJob: kotlinx.coroutines.Job? = null
    private fun startResendCountdown() {
        _resendSeconds.value = PAYMENT_RESEND_SECONDS
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (_resendSeconds.value > 0) {
                kotlinx.coroutines.delay(1000)
                _resendSeconds.value -= 1
            }
        }
    }

    fun verify() {
        val input = _otpInput.value.trim()
        if (input.length < 6) {
            _errorMessage.value = "Wrong code. 3 attempts left"
            return
        }

        val verificationResult = otpRepository.verify(input)
        when (verificationResult) {
            is PaymentOtpRepository.VerifyResult.Success -> {
                _verified.value = true
                _errorMessage.value = null
            }
            is PaymentOtpRepository.VerifyResult.Expired -> {
                _errorMessage.value = "Code expired. Request a new one"
            }
            is PaymentOtpRepository.VerifyResult.TooManyAttempts -> {
                _errorMessage.value = "Too many wrong attempts. Request a new code"
            }
            is PaymentOtpRepository.VerifyResult.WrongCode -> {
                _errorMessage.value = "Wrong code. ${verificationResult.attemptsLeft} attempts left"
            }
        }
    }

    fun clearState() {
        otpRepository.clear()
        _codeSent.value = false
        hasSentCode = false
        _verified.value = false
        _otpInput.value = ""
        _errorMessage.value = null
        _resendSeconds.value = 0
    }
}
