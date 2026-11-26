package com.example.mycoffeeapplication.utils

import com.example.mycoffeeapplication.data.model.BeanWeight
import com.example.mycoffeeapplication.data.model.Product

fun priceFor(product: Product, weight: BeanWeight): Int {
    return product.prices[weight] ?: product.price
}

fun calculatePrice(basePrice: Int, weight: BeanWeight, quantity: Int): Int {
    return basePrice * quantity
}

fun calculatePrice(product: Product, weight: BeanWeight, quantity: Int): Int {
    return priceFor(product, weight) * quantity
}

fun getUnitPrice(basePrice: Int, weight: BeanWeight): Int {
    return basePrice
}

fun getUnitPrice(product: Product, weight: BeanWeight): Int {
    return priceFor(product, weight)
}
