package com.example.mycoffeeapplication.domain.model

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val price: Int,
    val imageRes: Int,
    val longDescription: String = "A premium quality coffee bean selection, carefully roasted to perfection to deliver an exceptional taste and aroma.",
    val rating: Double = 4.8,
    val reviewCount: Int = 230
)
