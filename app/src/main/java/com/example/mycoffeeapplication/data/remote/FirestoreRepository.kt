package com.example.mycoffeeapplication.data.remote

import android.util.Log
import com.example.mycoffeeapplication.data.local.Order
import com.example.mycoffeeapplication.data.local.OrderItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object FirestoreRepository {
    private const val TAG = "FirestoreSync"
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    suspend fun saveUser(email: String, name: String, address: String?) {
        Log.d(TAG, "saveUser called")
        if (email.isBlank()) return
        withContext(Dispatchers.IO + NonCancellable) {
            try {
                val auth = FirebaseAuth.getInstance()
                if (auth.currentUser == null) {
                    try {
                        auth.signInAnonymously().await()
                    } catch (e: Exception) {
                        Log.e(TAG, "sign-in failed: ${e.javaClass.simpleName}: ${e.message}")
                    }
                }
                val normEmail = email.trim().lowercase()
                val userData = mapOf(
                    "email" to normEmail,
                    "name" to name.trim(),
                    "address" to (address?.trim() ?: ""),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                firestore.collection("users")
                    .document(normEmail)
                    .set(userData)
                    .await()
                Log.d(TAG, "user saved")
            } catch (e: Exception) {
                Log.e(TAG, "saveUser failed: ${e.javaClass.simpleName}: ${e.message}")
            }
        }
    }

    suspend fun saveOrder(order: Order, items: List<OrderItem>) {
        Log.d(TAG, "saveOrder called")
        withContext(Dispatchers.IO + NonCancellable) {
            try {
                val auth = FirebaseAuth.getInstance()
                if (auth.currentUser == null) {
                    try {
                        auth.signInAnonymously().await()
                    } catch (e: Exception) {
                        Log.e(TAG, "sign-in failed: ${e.javaClass.simpleName}: ${e.message}")
                    }
                }
                val docId = "${order.id}_${order.transactionId}"
                val itemsList = items.map { item ->
                    mapOf(
                        "productName" to item.productName,
                        "weight" to item.weight,
                        "quantity" to item.quantity,
                        "unitPrice" to item.unitPrice,
                        "totalPrice" to item.totalPrice
                    )
                }
                val orderData = mapOf(
                    "orderId" to docId,
                    "roomOrderId" to order.id,
                    "userEmail" to order.userEmail,
                    "totalAmount" to order.totalAmount,
                    "paymentMethod" to order.paymentMethod,
                    "transactionId" to order.transactionId,
                    "status" to order.status,
                    "deliveryAddress" to order.deliveryAddress,
                    "createdAt" to order.createdAt,
                    "items" to itemsList
                )
                firestore.collection("orders")
                    .document(docId)
                    .set(orderData)
                    .await()
                Log.d(TAG, "order saved")
            } catch (e: Exception) {
                Log.e(TAG, "saveOrder failed: ${e.javaClass.simpleName}: ${e.message}")
            }
        }
    }
}
