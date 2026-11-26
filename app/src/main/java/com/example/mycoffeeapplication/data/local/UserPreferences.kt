package com.example.mycoffeeapplication.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {
    companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val LOGGED_IN_EMAIL = stringPreferencesKey("logged_in_email")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_ADDRESS = stringPreferencesKey("user_address")
        val CART_DATA = stringPreferencesKey("cart_data")
        val BOOKMARKS = stringPreferencesKey("bookmarks")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN] ?: false
    }

    val loggedInEmail: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[LOGGED_IN_EMAIL]
    }

    val userName: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_NAME]
    }

    val userPhone: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_PHONE]
    }

    val userAddress: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_ADDRESS]
    }

    val cartData: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[CART_DATA]
    }

    val bookmarks: Flow<Set<Int>> = context.dataStore.data.map { preferences ->
        val str = preferences[BOOKMARKS] ?: ""
        if (str.isBlank()) emptySet()
        else str.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    suspend fun setLoggedIn(email: String, name: String) {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[LOGGED_IN_EMAIL] = email.trim().lowercase()
            preferences[USER_NAME] = name.trim()
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = false
            preferences.remove(LOGGED_IN_EMAIL)
            preferences.remove(USER_NAME)
        }
    }

    suspend fun saveName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_NAME] = name.trim()
        }
    }

    suspend fun savePhone(phone: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_PHONE] = phone.trim()
        }
    }

    suspend fun saveAddress(address: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_ADDRESS] = address.trim()
        }
    }

    suspend fun saveCart(cartString: String) {
        context.dataStore.edit { preferences ->
            preferences[CART_DATA] = cartString
        }
    }

    suspend fun saveBookmarks(bookmarkIds: Set<Int>) {
        context.dataStore.edit { preferences ->
            preferences[BOOKMARKS] = bookmarkIds.joinToString(",")
        }
    }
}
