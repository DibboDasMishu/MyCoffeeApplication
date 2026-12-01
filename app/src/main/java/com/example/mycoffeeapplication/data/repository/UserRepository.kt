// Repository handling user authentication, credentials hashing using Room and DataStore preferences.
package com.example.mycoffeeapplication.data.repository

import android.content.Context
import com.example.mycoffeeapplication.data.local.AppDatabase
import com.example.mycoffeeapplication.data.local.User
import com.example.mycoffeeapplication.data.local.UserPreferences
import com.example.mycoffeeapplication.data.remote.FirestoreRepository
import com.example.mycoffeeapplication.utils.hashPassword
import com.example.mycoffeeapplication.utils.verifyPassword
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class UserRepository(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val userDao = database.userDao()
    private val userPreferences = UserPreferences(context)

    val isLoggedInFlow: Flow<Boolean> = userPreferences.isLoggedIn
    val loggedInEmailFlow: Flow<String?> = userPreferences.loggedInEmail
    val userNameFlow: Flow<String?> = userPreferences.userName
    val userPhoneFlow: Flow<String?> = userPreferences.userPhone
    val userAddressFlow: Flow<String?> = userPreferences.userAddress

    suspend fun getUserByEmail(email: String): User? {
        val normEmail = email.trim().lowercase()
        return userDao.getUserByEmail(normEmail)
    }

    suspend fun saveUser(name: String, email: String, pass: String): Pair<Boolean, String> {
        val normEmail = email.trim().lowercase()
        val trimmedName = name.trim()
        val trimmedPass = pass.trim()

        val existingUser = userDao.getUserByEmail(normEmail)
        if (existingUser != null) {
            return Pair(false, "An account with this email already exists")
        }

        val (hash, salt) = hashPassword(trimmedPass)
        val passwordHash = "$salt:$hash"
        val newUser = User(
            email = normEmail,
            name = trimmedName,
            passwordHash = passwordHash
        )

        userDao.insertUser(newUser)
        userPreferences.setLoggedIn(normEmail, trimmedName)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                FirestoreRepository.saveUser(normEmail, trimmedName, getSavedAddress())
            } catch (_: Exception) {}
        }
        return Pair(true, "")
    }

    suspend fun validateLoginWithDetails(email: String, pass: String): Pair<Boolean, String> {
        val normEmail = email.trim().lowercase()
        val trimmedPass = pass.trim()

        val user = userDao.getUserByEmail(normEmail)
        if (user == null) {
            return Pair(false, "No account found with this email")
        }

        val parts = user.passwordHash.split(":")
        val isValid = if (parts.size == 2) {
            val salt = parts[0]
            val hash = parts[1]
            verifyPassword(trimmedPass, hash, salt)
        } else {
            false
        }

        if (!isValid) {
            return Pair(false, "Incorrect password")
        }

        userPreferences.setLoggedIn(normEmail, user.name)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                FirestoreRepository.saveUser(normEmail, user.name, getSavedAddress())
            } catch (_: Exception) {}
        }
        return Pair(true, "")
    }

    suspend fun validateLogin(email: String, pass: String): Boolean {
        return validateLoginWithDetails(email, pass).first
    }

    suspend fun logout() {
        userPreferences.clearSession()
    }

    suspend fun isLoggedIn(): Boolean {
        return userPreferences.isLoggedIn.first()
    }

    fun isLoggedInSync(): Boolean {
        return runBlocking { userPreferences.isLoggedIn.first() }
    }

    suspend fun getSavedEmail(): String {
        return userPreferences.loggedInEmail.first() ?: ""
    }

    fun getSavedEmailSync(): String {
        return runBlocking { userPreferences.loggedInEmail.first() ?: "" }
    }

    suspend fun getSavedName(): String {
        return userPreferences.userName.first() ?: "Coffee Lover"
    }

    fun getSavedNameSync(): String {
        return runBlocking { userPreferences.userName.first() ?: "Coffee Lover" }
    }

    suspend fun saveName(name: String) {
        userPreferences.saveName(name)
    }

    suspend fun savePhone(phone: String) {
        userPreferences.savePhone(phone)
    }

    suspend fun getSavedPhone(): String {
        return userPreferences.userPhone.first() ?: "+8801700000000"
    }

    fun getSavedPhoneSync(): String {
        return runBlocking { userPreferences.userPhone.first() ?: "+8801700000000" }
    }

    suspend fun saveAddress(address: String) {
        userPreferences.saveAddress(address)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                FirestoreRepository.saveUser(getSavedEmail(), getSavedName(), address)
            } catch (_: Exception) {}
        }
    }

    suspend fun getSavedAddress(): String {
        return userPreferences.userAddress.first() ?: "123 Coffee Street, Bean City"
    }

    fun getSavedAddressSync(): String {
        return runBlocking { userPreferences.userAddress.first() ?: "123 Coffee Street, Bean City" }
    }
}
