// Repository handling shopping cart state operations and flows with DataStore persistence.
package com.example.mycoffeeapplication.data.repository

import android.content.Context
import com.example.mycoffeeapplication.data.local.UserPreferences
import com.example.mycoffeeapplication.data.model.BeanWeight
import com.example.mycoffeeapplication.data.model.CartItem
import com.example.mycoffeeapplication.data.model.Product
import com.example.mycoffeeapplication.data.model.ProductCategory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CartRepository(context: Context) {
    private val userPreferences = UserPreferences(context)
    private val productRepository = ProductRepository()
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    init {
        scope.launch {
            val savedCartStr = userPreferences.cartData.first() ?: ""
            val parsedItems = parseCartString(savedCartStr)
            _cartItems.value = parsedItems
        }
    }

    private fun parseCartString(str: String): List<CartItem> {
        if (str.isBlank()) return emptyList()
        val productsMap = productRepository.getProducts().associateBy { it.id }
        val items = mutableListOf<CartItem>()
        for (part in str.split(";")) {
            val tokens = part.split(":")
            if (tokens.size >= 3) {
                val productId = tokens[0].toIntOrNull()
                val optionToken = tokens[1]
                val qty = tokens[2].toIntOrNull() ?: 1
                if (productId != null) {
                    val product = productsMap[productId]
                    if (product != null) {
                        if (product.category == ProductCategory.BEANS) {
                            val weight = try {
                                BeanWeight.valueOf(optionToken)
                            } catch (e: Exception) {
                                BeanWeight.entries.find { it.label == optionToken || it.name == optionToken } ?: BeanWeight.G250
                            }
                            items.add(CartItem(product = product, weight = weight, optionLabel = weight.label, quantity = qty))
                        } else {
                            val option = product.options.find { it.label == optionToken } ?: product.options.firstOrNull()
                            val label = option?.label ?: optionToken
                            val price = option?.price ?: product.price
                            items.add(CartItem(product = product, weight = null, optionLabel = label, quantity = qty, customUnitPrice = price))
                        }
                    }
                }
            }
        }
        return items
    }

    private fun persistCart(items: List<CartItem>) {
        val str = items.joinToString(";") { "${it.product.id}:${it.weight?.name ?: it.optionLabel}:${it.quantity}" }
        scope.launch {
            userPreferences.saveCart(str)
        }
    }

    fun addToCart(product: Product, optionLabel: String, quantity: Int, weight: BeanWeight? = null, customPrice: Int? = null) {
        val current = _cartItems.value.toMutableList()
        val existingIndex = current.indexOfFirst { it.product.id == product.id && it.optionLabel == optionLabel }
        if (existingIndex >= 0) {
            val existing = current[existingIndex]
            current[existingIndex] = existing.copy(quantity = existing.quantity + quantity)
        } else {
            current.add(CartItem(product = product, weight = weight, optionLabel = optionLabel, quantity = quantity, customUnitPrice = customPrice))
        }
        _cartItems.value = current
        persistCart(current)
    }

    fun addToCart(product: Product, weight: BeanWeight, quantity: Int) {
        addToCart(product = product, optionLabel = weight.label, quantity = quantity, weight = weight)
    }

    fun updateQuantity(productId: Int, optionLabel: String, newQuantity: Int) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == productId && it.optionLabel == optionLabel }
        if (index >= 0) {
            if (newQuantity <= 0) {
                current.removeAt(index)
            } else {
                current[index] = current[index].copy(quantity = newQuantity)
            }
            _cartItems.value = current
            persistCart(current)
        }
    }

    fun removeFromCart(productId: Int, optionLabel: String) {
        val current = _cartItems.value.toMutableList()
        current.removeAll { it.product.id == productId && it.optionLabel == optionLabel }
        _cartItems.value = current
        persistCart(current)
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        persistCart(emptyList())
    }
}
