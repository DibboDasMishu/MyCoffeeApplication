package com.example.mycoffeeapplication.domain.model

data class CartItem(
    val product: Product,
    val size: String = "M",
    val quantity: Int = 1
)
