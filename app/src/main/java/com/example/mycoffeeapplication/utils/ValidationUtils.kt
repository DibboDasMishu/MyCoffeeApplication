package com.example.mycoffeeapplication.utils

import android.util.Patterns

data class PasswordRule(val label: String, val isMet: Boolean)

fun passwordRules(password: String): List<PasswordRule> = listOf(
    PasswordRule("At least 8 characters", password.length >= 8),
    PasswordRule("Uppercase letter (A-Z)", password.any { it.isUpperCase() }),
    PasswordRule("Lowercase letter (a-z)", password.any { it.isLowerCase() }),
    PasswordRule("Digit (0-9)", password.any { it.isDigit() }),
    PasswordRule(
        "Special character (! @ # $ % & *)",
        password.any { !it.isLetterOrDigit() && !it.isWhitespace() }
    )
)

fun isPasswordValid(password: String): Boolean =
    passwordRules(password).all { it.isMet }

fun isValidEmail(email: String): Boolean =
    Patterns.EMAIL_ADDRESS.matcher(email.trim().lowercase()).matches()
