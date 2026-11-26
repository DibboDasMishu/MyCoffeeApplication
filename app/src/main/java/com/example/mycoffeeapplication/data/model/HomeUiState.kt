// Represents home screen UI state including products, search query, selected category, price range, bookmarks, and cart items.
package com.example.mycoffeeapplication.data.model

data class HomeUiState(
    val products: List<Product> = emptyList(),
    val filteredProducts: List<Product> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val priceRange: ClosedFloatingPointRange<Float> = 0f..5000f,
    val bookmarks: Set<Int> = emptySet(),
    val cartItems: List<CartItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
