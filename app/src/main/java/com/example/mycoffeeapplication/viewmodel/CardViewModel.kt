package com.example.mycoffeeapplication.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mycoffeeapplication.utils.CardValidators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CardViewModel : ViewModel() {
    private val _cardholderName = MutableStateFlow("")
    val cardholderName: StateFlow<String> = _cardholderName.asStateFlow()

    private val _cardNumber = MutableStateFlow("")
    val cardNumber: StateFlow<String> = _cardNumber.asStateFlow()

    private val _expiryDate = MutableStateFlow("")
    val expiryDate: StateFlow<String> = _expiryDate.asStateFlow()

    private val _cvc = MutableStateFlow("")
    val cvc: StateFlow<String> = _cvc.asStateFlow()

    private val _last4Digits = MutableStateFlow("4242")
    val last4Digits: StateFlow<String> = _last4Digits.asStateFlow()

    private val _cardType = MutableStateFlow("Card")
    val cardType: StateFlow<String> = _cardType.asStateFlow()

    fun setCardholderName(name: String) {
        if (name.all { it.isLetter() || it.isWhitespace() || it == '.' || it == '-' || it == '\'' }) {
            _cardholderName.value = name
        }
    }

    fun setCardNumber(number: String) {
        val formatted = CardValidators.formatCardNumber(number)
        _cardNumber.value = formatted
        val digits = formatted.filter { it.isDigit() }
        if (digits.length >= 4) {
            _last4Digits.value = digits.takeLast(4)
        }
        _cardType.value = CardValidators.getCardType(digits)
    }

    fun setExpiryDate(expiry: String) {
        val formatted = CardValidators.formatExpiryDate(expiry)
        _expiryDate.value = formatted
    }

    fun setCvc(cvcInput: String) {
        val digits = cvcInput.filter { it.isDigit() }.take(3)
        _cvc.value = digits
    }

    val isNameValid: Boolean
        get() = CardValidators.isValidCardholderName(_cardholderName.value)

    val isNumberValid: Boolean
        get() = CardValidators.isValidCardNumber(_cardNumber.value)

    val isExpiryValid: Boolean
        get() = CardValidators.isValidExpiry(_expiryDate.value)

    val isCvcValid: Boolean
        get() = _cvc.value.length == 3

    val isFormValid: Boolean
        get() = isNameValid && isNumberValid && isExpiryValid && isCvcValid

    fun clearCardData() {
        _cardholderName.value = ""
        _cardNumber.value = ""
        _expiryDate.value = ""
        _cvc.value = ""
        _last4Digits.value = "4242"
        _cardType.value = "Card"
    }
}
