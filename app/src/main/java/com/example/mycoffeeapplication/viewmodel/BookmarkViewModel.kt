package com.example.mycoffeeapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycoffeeapplication.data.local.UserPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookmarkViewModel(application: Application) : AndroidViewModel(application) {
    private val userPreferences = UserPreferences(application)

    val bookmarks: StateFlow<Set<Int>> = userPreferences.bookmarks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptySet()
    )

    fun toggleBookmark(productId: Int) {
        viewModelScope.launch {
            val current = bookmarks.value.toMutableSet()
            if (current.contains(productId)) {
                current.remove(productId)
            } else {
                current.add(productId)
            }
            userPreferences.saveBookmarks(current)
        }
    }
}
