package com.example.mycoffeeapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.mycoffeeapplication.data.repository.CartRepository
import com.example.mycoffeeapplication.data.model.BeanWeight
import com.example.mycoffeeapplication.data.model.CartItem
import com.example.mycoffeeapplication.data.model.Product
import kotlinx.coroutines.flow.StateFlow

class CartViewModel(application: Application) : AndroidViewModel(application) {
    private val cartRepository = CartRepository(application)
    val cartItems: StateFlow<List<CartItem>> = cartRepository.cartItems

    fun addToCart(product: Product, weight: BeanWeight, quantity: Int) {
        cartRepository.addToCart(product, weight, quantity)
    }

    fun addToCart(product: Product, optionLabel: String, quantity: Int, weight: BeanWeight? = null, customPrice: Int? = null) {
        cartRepository.addToCart(product, optionLabel, quantity, weight, customPrice)
    }

    fun updateQuantity(productId: Int, optionLabel: String, quantity: Int) {
        cartRepository.updateQuantity(productId, optionLabel, quantity)
    }

    fun updateQuantity(productId: Int, weight: BeanWeight, quantity: Int) {
        cartRepository.updateQuantity(productId, weight.label, quantity)
    }

    fun removeFromCart(productId: Int, optionLabel: String) {
        cartRepository.removeFromCart(productId, optionLabel)
    }

    fun removeFromCart(productId: Int, weight: BeanWeight) {
        cartRepository.removeFromCart(productId, weight.label)
    }

    fun clearCart() {
        cartRepository.clearCart()
    }
}
