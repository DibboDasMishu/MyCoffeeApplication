package com.example.mycoffeeapplication.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycoffeeapplication.data.repository.CartRepository
import com.example.mycoffeeapplication.data.repository.ProductRepository
import com.example.mycoffeeapplication.domain.model.CartItem
import com.example.mycoffeeapplication.domain.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CoffeeUiState(
    val products: List<Product> = emptyList(),
    val filteredProducts: List<Product> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val priceRange: ClosedFloatingPointRange<Float> = 0f..1000f,
    val bookmarks: Set<Int> = emptySet(),
    val cartItems: List<CartItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class CoffeeViewModel : ViewModel() {
    private val productRepository = ProductRepository()
    private val cartRepository = CartRepository()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _priceRange = MutableStateFlow(0f..1000f)
    val priceRange: StateFlow<ClosedFloatingPointRange<Float>> = _priceRange.asStateFlow()

    private val _bookmarks = MutableStateFlow<Set<Int>>(emptySet())
    val bookmarks: StateFlow<Set<Int>> = _bookmarks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val allProducts: List<Product> = productRepository.getProducts()
    val cartItems: StateFlow<List<CartItem>> = cartRepository.cartItems

    val uiState: StateFlow<CoffeeUiState> = combine(
        _searchQuery,
        _selectedCategory,
        _priceRange,
        _bookmarks,
        cartItems,
        _isLoading,
        _errorMessage
    ) { query, category, priceRange, bookmarks, cart, loading, error ->
        val filtered = allProducts.filter { product ->
            val matchesSearch = product.name.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true)
            val matchesCategory = category == "All" || product.name.contains(category, ignoreCase = true)
            val matchesPrice = product.price.toFloat() in priceRange
            matchesSearch && matchesCategory && matchesPrice
        }
        CoffeeUiState(
            products = allProducts,
            filteredProducts = filtered,
            searchQuery = query,
            selectedCategory = category,
            priceRange = priceRange,
            bookmarks = bookmarks,
            cartItems = cart,
            isLoading = loading,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CoffeeUiState(products = allProducts, filteredProducts = allProducts)
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setPriceRange(range: ClosedFloatingPointRange<Float>) {
        _priceRange.value = range
    }

    fun toggleBookmark(productId: Int) {
        val current = _bookmarks.value.toMutableSet()
        if (current.contains(productId)) {
            current.remove(productId)
        } else {
            current.add(productId)
        }
        _bookmarks.value = current
    }

    fun addToCart(product: Product, size: String, quantity: Int) {
        cartRepository.addToCart(product, size, quantity)
    }

    fun updateCartQuantity(productId: Int, size: String, quantity: Int) {
        cartRepository.updateQuantity(productId, size, quantity)
    }

    fun removeFromCart(productId: Int, size: String) {
        cartRepository.removeFromCart(productId, size)
    }

    fun clearCart() {
        cartRepository.clearCart()
    }
}
