package com.example.mycoffeeapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userEmail: String,
    val totalAmount: Double,
    val paymentMethod: String,
    val transactionId: String,
    val status: String, // "Paid" or "Cash on Delivery"
    val deliveryAddress: String,
    val createdAt: Long = System.currentTimeMillis()
)
