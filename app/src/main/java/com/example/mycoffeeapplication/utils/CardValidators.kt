package com.example.mycoffeeapplication.utils

import java.util.Calendar

object CardValidators {
    fun formatCardNumber(input: String): String {
        val digits = input.filter { it.isDigit() }.take(16)
        return digits.chunked(4).joinToString(" ")
    }

    fun formatExpiry(input: String): String {
        return formatExpiryDate(input)
    }

    fun formatExpiryDate(input: String): String {
        val digits = input.filter { it.isDigit() }.take(4)
        return if (digits.length > 2) {
            "${digits.substring(0, 2)}/${digits.substring(2)}"
        } else {
            digits
        }
    }

    fun isNameValid(name: String): Boolean = isValidCardholderName(name)

    fun isValidCardholderName(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.length < 2) return false
        val collapsed = trimmed.replace(Regex("\\s+"), " ")
        val pattern = Regex("^[A-Za-z][A-Za-z .'-]{1,}$")
        return pattern.matches(collapsed)
    }

    fun isCardNumberValid(cardNumber: String): Boolean = isValidCardNumber(cardNumber)

    fun isValidCardNumber(cardNumber: String): Boolean {
        val digits = cardNumber.filter { it.isDigit() }
        if (digits.length != 16) return false
        return luhnCheck(digits)
    }

    fun luhnCheck(digits: String): Boolean {
        var sum = 0
        var alternate = false
        for (i in digits.length - 1 downTo 0) {
            val n = digits[i].toString().toIntOrNull() ?: return false
            var v = n
            if (alternate) {
                v *= 2
                if (v > 9) {
                    v -= 9
                }
            }
            sum += v
            alternate = !alternate
        }
        return sum % 10 == 0
    }

    fun isExpiryValid(expiry: String): Boolean = isValidExpiry(expiry)

    fun isValidExpiry(expiry: String): Boolean {
        val parts = expiry.split("/")
        if (parts.size != 2) return false
        val month = parts[0].toIntOrNull() ?: return false
        val year = parts[1].toIntOrNull() ?: return false
        if (month !in 1..12) return false

        val fullYear = 2000 + year
        val calendar = Calendar.getInstance()
        val currentYear = calendar.get(Calendar.YEAR)
        val currentMonth = calendar.get(Calendar.MONTH) + 1

        if (fullYear < currentYear) return false
        if (fullYear == currentYear && month < currentMonth) return false

        return true
    }

    fun isCvcValid(cvc: String): Boolean {
        val digits = cvc.filter { it.isDigit() }
        return digits.length == 3
    }

    fun cardType(cardNumber: String): String = getCardType(cardNumber)

    fun getCardType(cardNumber: String): String {
        val digits = cardNumber.filter { it.isDigit() }
        if (digits.startsWith("4")) {
            return "Visa"
        }
        if (digits.length >= 2) {
            val prefix2 = digits.substring(0, 2).toIntOrNull() ?: 0
            if (prefix2 in 51..55) {
                return "Mastercard"
            }
        }
        if (digits.length >= 4) {
            val prefix4 = digits.substring(0, 4).toIntOrNull() ?: 0
            if (prefix4 in 2221..2720) {
                return "Mastercard"
            }
        }
        return if (digits.isNotEmpty()) "Card" else ""
    }

    fun firstProblem(name: String, cardNumber: String, expiry: String, cvc: String): String? {
        if (!isNameValid(name)) return "Check the cardholder name"
        if (!isCardNumberValid(cardNumber)) return "Check the card number"
        if (!isExpiryValid(expiry)) return "Check the expiry date"
        if (!isCvcValid(cvc)) return "Check the CVC"
        return null
    }

    fun maskCardNumber(cardNumber: String): String {
        val digits = cardNumber.filter { it.isDigit() }
        val last4 = if (digits.length >= 4) digits.takeLast(4) else "4242"
        return "**** **** **** $last4"
    }
}
