// ViewModel managing home screen products, search, categories, price range, bookmarks, and cart state.
package com.example.mycoffeeapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycoffeeapplication.data.local.UserPreferences
import com.example.mycoffeeapplication.data.repository.CartRepository
import com.example.mycoffeeapplication.data.repository.ProductRepository
import com.example.mycoffeeapplication.data.model.BeanWeight
import com.example.mycoffeeapplication.data.model.CartItem
import com.example.mycoffeeapplication.data.model.HomeUiState
import com.example.mycoffeeapplication.data.model.Product
import com.example.mycoffeeapplication.data.model.ProductCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val productRepository = ProductRepository()
    private val cartRepository = CartRepository(application)
    private val userPreferences = UserPreferences(application)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _priceRange = MutableStateFlow(0f..5000f)
    val priceRange: StateFlow<ClosedFloatingPointRange<Float>> = _priceRange.asStateFlow()

    val bookmarks: StateFlow<Set<Int>> = userPreferences.bookmarks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptySet()
    )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val allProducts: List<Product> = productRepository.getProducts()
    val cartItems: StateFlow<List<CartItem>> = cartRepository.cartItems

    val uiState: StateFlow<HomeUiState> = combine(
        combine(_searchQuery, _selectedCategory, _priceRange) { query, category, range ->
            Triple(query, category, range)
        },
        combine(bookmarks, cartItems, _isLoading) { bookmarks, cart, loading ->
            Triple(bookmarks, cart, loading)
        },
        _errorMessage
    ) { t1, t2, error ->
        val query = t1.first
        val category = t1.second
        val priceRange = t1.third
        val bookmarks = t2.first
        val cart = t2.second
        val loading = t2.third

        val filtered = allProducts.filter { product ->
            val matchesSearch = query.isBlank() || 
                product.name.contains(query.trim(), ignoreCase = true) ||
                product.description.contains(query.trim(), ignoreCase = true) ||
                product.longDescription.contains(query.trim(), ignoreCase = true)

            val matchesCategory = when {
                category.equals("All", ignoreCase = true) -> true
                category.equals("Cakes", ignoreCase = true) -> product.category == ProductCategory.CAKES
                else -> product.category == ProductCategory.BEANS && (
                    product.name.equals(category, ignoreCase = true) ||
                    product.description.contains(category, ignoreCase = true) ||
                    product.longDescription.contains(category, ignoreCase = true)
                )
            }

            val basePrice = if (product.category == ProductCategory.CAKES) {
                product.options.firstOrNull()?.price ?: product.price
            } else {
                product.price
            }
            val matchesPrice = basePrice.toFloat() in priceRange

            matchesSearch && matchesCategory && matchesPrice
        }
        HomeUiState(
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
        started = SharingStarted.Eagerly,
        initialValue = HomeUiState(products = allProducts, filteredProducts = allProducts)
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

    fun addToCart(product: Product) {
        if (product.category == ProductCategory.CAKES) {
            val firstOpt = product.options.firstOrNull()
            val label = firstOpt?.label ?: "1 lb"
            val price = firstOpt?.price ?: product.price
            cartRepository.addToCart(product, label, 1, null, price)
        } else {
            cartRepository.addToCart(product, BeanWeight.G250, 1)
        }
    }

    fun addToCart(product: Product, weight: BeanWeight, quantity: Int) {
        cartRepository.addToCart(product, weight, quantity)
    }

    fun addToCart(product: Product, optionLabel: String, quantity: Int, weight: BeanWeight? = null, customPrice: Int? = null) {
        cartRepository.addToCart(product, optionLabel, quantity, weight, customPrice)
    }
}
