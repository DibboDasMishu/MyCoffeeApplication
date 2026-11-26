// ViewModel managing user authentication state, login, signup, profile updates, and logout.
package com.example.mycoffeeapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycoffeeapplication.data.model.AuthUiState
import com.example.mycoffeeapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userRepository.isLoggedInFlow.collectLatest { isLoggedIn ->
                val name = userRepository.getSavedName()
                val email = userRepository.getSavedEmail()
                _uiState.value = _uiState.value.copy(
                    isLoggedIn = isLoggedIn,
                    userName = name,
                    userEmail = email
                )
            }
        }
    }

    suspend fun login(email: String, pass: String): Pair<Boolean, String> {
        if (email.isBlank() || pass.isBlank()) {
            val err = "Email and password cannot be empty"
            _uiState.value = _uiState.value.copy(errorMessage = err)
            return Pair(false, err)
        }
        val normEmail = email.trim().lowercase()
        val (success, errorMsg) = userRepository.validateLoginWithDetails(normEmail, pass)
        if (success) {
            val name = userRepository.getSavedName()
            _uiState.value = _uiState.value.copy(
                isLoggedIn = true,
                userName = name,
                userEmail = normEmail,
                errorMessage = null
            )
        } else {
            _uiState.value = _uiState.value.copy(errorMessage = errorMsg)
        }
        return Pair(success, errorMsg)
    }

    suspend fun saveUserAfterOtp(name: String, email: String, pass: String): Pair<Boolean, String> {
        val normEmail = email.trim().lowercase()
        val normName = name.trim()
        val result = userRepository.saveUser(normName, normEmail, pass)
        if (result.first) {
            _uiState.value = _uiState.value.copy(
                isLoggedIn = true,
                userName = normName,
                userEmail = normEmail,
                errorMessage = null
            )
        } else {
            _uiState.value = _uiState.value.copy(errorMessage = result.second)
        }
        return result
    }

    suspend fun isEmailAvailable(email: String): Boolean {
        val normEmail = email.trim().lowercase()
        return userRepository.getUserByEmail(normEmail) == null
    }

    fun logout() {
        viewModelScope.launch {
            userRepository.logout()
            _uiState.value = AuthUiState(isLoggedIn = false)
        }
    }

    fun updateProfile(name: String, phone: String, address: String) {
        viewModelScope.launch {
            userRepository.savePhone(phone)
            userRepository.saveAddress(address)
            userRepository.saveName(name)
            _uiState.value = _uiState.value.copy(userName = name)
        }
    }

    fun updateName(name: String) {
        viewModelScope.launch {
            userRepository.saveName(name)
            _uiState.value = _uiState.value.copy(userName = name)
        }
    }
}
