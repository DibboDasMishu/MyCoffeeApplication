// ViewModel managing payment method selection, order total, and fake bKash payment flow state.
package com.example.mycoffeeapplication.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mycoffeeapplication.data.model.CartItem
import com.example.mycoffeeapplication.data.model.PaymentMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class PaymentStep {
    METHOD_SELECTION,
    BKASH_NUMBER,
    BKASH_OTP,
    BKASH_PIN,
    LOADING,
    SUCCESS
}

class PaymentViewModel : ViewModel() {
    private val _selectedPaymentMethod = MutableStateFlow(PaymentMethod.BKASH)
    val selectedPaymentMethod: StateFlow<PaymentMethod> = _selectedPaymentMethod.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _paymentStep = MutableStateFlow(PaymentStep.METHOD_SELECTION)
    val paymentStep: StateFlow<PaymentStep> = _paymentStep.asStateFlow()

    private val _bKashNumber = MutableStateFlow("")
    val bKashNumber: StateFlow<String> = _bKashNumber.asStateFlow()

    private val _generatedOtp = MutableStateFlow("")
    val generatedOtp: StateFlow<String> = _generatedOtp.asStateFlow()

    private val _userOtpInput = MutableStateFlow("")
    val userOtpInput: StateFlow<String> = _userOtpInput.asStateFlow()

    private val _otpAttempts = MutableStateFlow(0)
    val otpAttempts: StateFlow<Int> = _otpAttempts.asStateFlow()

    private val _bKashPin = MutableStateFlow("")
    val bKashPin: StateFlow<String> = _bKashPin.asStateFlow()

    private val _transactionId = MutableStateFlow("")
    val transactionId: StateFlow<String> = _transactionId.asStateFlow()

    private val _transactionDate = MutableStateFlow("")
    val transactionDate: StateFlow<String> = _transactionDate.asStateFlow()

    private val _cardLast4 = MutableStateFlow("4242")
    val cardLast4: StateFlow<String> = _cardLast4.asStateFlow()

    private val _cardType = MutableStateFlow("Card")
    val cardType: StateFlow<String> = _cardType.asStateFlow()

    fun setCardInfo(last4: String, type: String) {
        _cardLast4.value = last4
        _cardType.value = type
    }

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val subtotal: Double
        get() = _cartItems.value.sumOf { it.totalPrice.toDouble() }

    val deliveryCharge: Double
        get() = if (_cartItems.value.isNotEmpty()) 60.0 else 0.0

    val orderTotal: Double
        get() = subtotal + deliveryCharge

    fun setCartItems(items: List<CartItem>) {
        _cartItems.value = items
    }

    fun setPaymentMethod(method: PaymentMethod) {
        _selectedPaymentMethod.value = method
    }

    fun setPaymentStep(step: PaymentStep) {
        _paymentStep.value = step
    }

    fun setBKashNumber(number: String) {
        _bKashNumber.value = number
        _errorMessage.value = null
    }

    fun setUserOtpInput(otp: String) {
        _userOtpInput.value = otp
        _errorMessage.value = null
    }

    fun setBKashPin(pin: String) {
        _bKashPin.value = pin
        _errorMessage.value = null
    }

    fun generateAndSendOtp() {
        val num = _bKashNumber.value.trim()
        if (num.length != 11 || !num.startsWith("01")) {
            _errorMessage.value = "Please enter a valid 11-digit bKash number starting with 01"
            return
        }
        val otp = "%06d".format(Random.nextInt(0, 1000000))
        _generatedOtp.value = otp
        _otpAttempts.value = 0
        _errorMessage.value = "Demo code: $otp"
        _paymentStep.value = PaymentStep.BKASH_OTP
    }

    fun verifyOtpAndProceed() {
        val input = _userOtpInput.value.trim()
        if (input != _generatedOtp.value) {
            val currentAttempts = _otpAttempts.value + 1
            _otpAttempts.value = currentAttempts
            if (currentAttempts >= 3) {
                _errorMessage.value = "Maximum attempts reached. Please start over."
                _paymentStep.value = PaymentStep.BKASH_NUMBER
            } else {
                _errorMessage.value = "Incorrect code. ${3 - currentAttempts} attempts left."
            }
            return
        }
        _errorMessage.value = null
        _paymentStep.value = PaymentStep.BKASH_PIN
    }

    fun confirmPinAndPay() {
        val pin = _bKashPin.value.trim()
        if (pin.length != 5) {
            _errorMessage.value = "Please enter a valid 5-digit PIN"
            return
        }
        _errorMessage.value = null
        _paymentStep.value = PaymentStep.LOADING
    }

    fun completeSuccess() {
        val txId = "TXN" + Random.nextBytes(4).joinToString("") { "%02X".format(it) }
        val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        _transactionId.value = txId
        _transactionDate.value = dateFormat.format(Date())
        _paymentStep.value = PaymentStep.SUCCESS
        _bKashPin.value = ""
    }

    fun resetFlow() {
        _paymentStep.value = PaymentStep.METHOD_SELECTION
        _bKashNumber.value = ""
        _userOtpInput.value = ""
        _bKashPin.value = ""
        _otpAttempts.value = 0
        _errorMessage.value = null
    }
}
