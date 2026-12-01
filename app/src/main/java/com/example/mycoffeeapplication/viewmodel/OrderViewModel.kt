package com.example.mycoffeeapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycoffeeapplication.data.local.OrderWithItems
import com.example.mycoffeeapplication.data.model.CartItem
import com.example.mycoffeeapplication.data.remote.FirestoreRepository
import com.example.mycoffeeapplication.data.repository.OrderRepository
import com.example.mycoffeeapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OrderViewModel(application: Application) : AndroidViewModel(application) {
    private val orderRepository = OrderRepository(application)
    private val userRepository = UserRepository(application)

    val userEmail = userRepository.loggedInEmailFlow

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val orders: StateFlow<List<OrderWithItems>> = userRepository.loggedInEmailFlow
        .flatMapLatest { email ->
            if (email.isNullOrBlank()) flowOf(emptyList())
            else orderRepository.getOrdersForUser(email)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    fun saveOrder(
        userEmail: String,
        totalAmount: Double,
        paymentMethod: String,
        transactionId: String,
        status: String,
        deliveryAddress: String,
        cartItems: List<CartItem>,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val (order, orderItems) = orderRepository.saveOrder(
                userEmail = userEmail,
                totalAmount = totalAmount,
                paymentMethod = paymentMethod,
                transactionId = transactionId,
                status = status,
                deliveryAddress = deliveryAddress,
                cartItems = cartItems
            )
            viewModelScope.launch {
                try {
                    FirestoreRepository.saveOrder(order, orderItems)
                } catch (_: Exception) {}
            }
            onComplete()
        }
    }
}
