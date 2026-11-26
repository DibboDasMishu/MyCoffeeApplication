package com.example.mycoffeeapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycoffeeapplication.data.repository.UserRepository
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)

    fun getSavedName(): String = userRepository.getSavedNameSync()
    fun getSavedEmail(): String = userRepository.getSavedEmailSync()
    fun getSavedAddress(): String = userRepository.getSavedAddressSync()
    fun saveName(name: String) {
        viewModelScope.launch {
            userRepository.saveName(name)
        }
    }
    fun logout() {
        viewModelScope.launch {
            userRepository.logout()
        }
    }
}
