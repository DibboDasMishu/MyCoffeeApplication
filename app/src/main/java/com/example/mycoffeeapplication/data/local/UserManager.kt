// Manages user session and local data persistence via UserRepository.
package com.example.mycoffeeapplication.data.local

import android.content.Context
import com.example.mycoffeeapplication.data.repository.UserRepository

object UserManager {
    suspend fun saveUser(context: Context, name: String, email: String, pass: String): Pair<Boolean, String> {
        return UserRepository(context).saveUser(name, email, pass)
    }

    fun getSavedName(context: Context): String {
        return UserRepository(context).getSavedNameSync()
    }

    fun getSavedPhone(context: Context): String {
        return UserRepository(context).getSavedPhoneSync()
    }

    suspend fun savePhone(context: Context, phone: String) {
        UserRepository(context).savePhone(phone)
    }

    fun getSavedAddress(context: Context): String {
        return UserRepository(context).getSavedAddressSync()
    }

    suspend fun saveAddress(context: Context, address: String) {
        UserRepository(context).saveAddress(address)
    }

    fun getSavedEmail(context: Context): String {
        return UserRepository(context).getSavedEmailSync()
    }

    suspend fun validateLogin(context: Context, emailInput: String, passInput: String): Boolean {
        return UserRepository(context).validateLogin(emailInput, passInput)
    }

    suspend fun validateLoginWithDetails(context: Context, emailInput: String, passInput: String): Pair<Boolean, String> {
        return UserRepository(context).validateLoginWithDetails(emailInput, passInput)
    }

    fun isLoggedIn(context: Context): Boolean {
        return UserRepository(context).isLoggedInSync()
    }

    suspend fun logout(context: Context) {
        UserRepository(context).logout()
    }
}
