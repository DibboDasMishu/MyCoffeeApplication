package com.example.mycoffeeapplication.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.mycoffeeapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthUiState(
    val isLoggedIn: Boolean = false,
    val userName: String = "",
    val userEmail: String = "",
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)

    private val _uiState = MutableStateFlow(
        AuthUiState(
            isLoggedIn = userRepository.isLoggedIn(),
            userName = userRepository.getSavedName(),
            userEmail = userRepository.getSavedEmail()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, pass: String): Boolean {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Email and password cannot be empty")
            return false
        }
        val success = userRepository.validateLogin(email, pass)
        if (success) {
            _uiState.value = _uiState.value.copy(
                isLoggedIn = true,
                userName = userRepository.getSavedName(),
                userEmail = userRepository.getSavedEmail(),
                errorMessage = null
            )
        } else {
            _uiState.value = _uiState.value.copy(errorMessage = "Invalid email or password")
        }
        return success
    }

    fun signup(name: String, email: String, pass: String): Boolean {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "All fields are required")
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Invalid email format")
            return false
        }
        if (pass.length < 6) {
            _uiState.value = _uiState.value.copy(errorMessage = "Password must be at least 6 characters")
            return false
        }
        userRepository.saveUser(name, email, pass)
        _uiState.value = _uiState.value.copy(
            isLoggedIn = true,
            userName = name,
            userEmail = email,
            errorMessage = null
        )
        return true
    }

    fun logout() {
        userRepository.logout()
        _uiState.value = AuthUiState(isLoggedIn = false)
    }

    fun updateProfile(name: String, phone: String, address: String) {
        userRepository.savePhone(phone)
        userRepository.saveAddress(address)
        _uiState.value = _uiState.value.copy(userName = name)
    }
}
