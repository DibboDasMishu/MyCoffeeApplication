package com.example.mycoffeeapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycoffeeapplication.data.repository.UserRepository
import com.example.mycoffeeapplication.data.source.StaticDataSource
import kotlinx.coroutines.launch

class LocationViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)

    fun getSavedAddress(): String = userRepository.getSavedAddressSync()

    fun saveAddress(address: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            userRepository.saveAddress(address)
            onComplete()
        }
    }

    fun getCityAreasMap(): Map<String, List<String>> {
        return StaticDataSource.cityAreasMap
    }
}
