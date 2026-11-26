// Represents authentication UI state including login status, user name, email, loading, and error messages.
package com.example.mycoffeeapplication.data.model

data class AuthUiState(
    val isLoggedIn: Boolean = false,
    val userName: String = "",
    val userEmail: String = "",
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)
