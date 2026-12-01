package com.example.mycoffeeapplication.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.mycoffeeapplication.data.local.AppDatabase
import com.example.mycoffeeapplication.data.local.Order
import com.example.mycoffeeapplication.data.local.OrderItem
import com.example.mycoffeeapplication.data.local.OrderWithItems
import com.example.mycoffeeapplication.data.model.CartItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class OrderRepository(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val orderDao = database.orderDao()

    fun getOrdersForUser(email: String): Flow<List<OrderWithItems>> {
        if (email.isBlank()) return flowOf(emptyList())
        return orderDao.getOrdersForUser(email.trim().lowercase())
    }

    suspend fun saveOrder(
        userEmail: String,
        totalAmount: Double,
        paymentMethod: String,
        transactionId: String,
        status: String,
        deliveryAddress: String,
        cartItems: List<CartItem>
    ): Pair<Order, List<OrderItem>> {
        return database.withTransaction {
            val order = Order(
                userEmail = userEmail.trim().lowercase(),
                totalAmount = totalAmount,
                paymentMethod = paymentMethod,
                transactionId = transactionId,
                status = status,
                deliveryAddress = deliveryAddress
            )
            val orderId = orderDao.insertOrder(order)
            val insertedOrder = order.copy(id = orderId)
            val orderItems = cartItems.map { cartItem ->
                OrderItem(
                    orderId = orderId,
                    productName = cartItem.product.name,
                    weight = cartItem.optionLabel,
                    quantity = cartItem.quantity,
                    unitPrice = cartItem.unitPrice.toDouble(),
                    totalPrice = cartItem.totalPrice.toDouble()
                )
            }
            orderDao.insertOrderItems(orderItems)
            Pair(insertedOrder, orderItems)
        }
    }
}
