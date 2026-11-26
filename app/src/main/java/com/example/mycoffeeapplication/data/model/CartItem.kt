// Represents a product item added to the shopping cart with option/weight and quantity.
package com.example.mycoffeeapplication.data.model

import com.example.mycoffeeapplication.utils.priceFor

data class CartItem(
    val product: Product,
    val weight: BeanWeight? = null,
    val optionLabel: String = weight?.label ?: (product.options.firstOrNull()?.label ?: "1 lb"),
    val quantity: Int = 1,
    val customUnitPrice: Int? = null
) {
    val unitPrice: Int
        get() = customUnitPrice ?: weight?.let { priceFor(product, it) } ?: if (product.options.isNotEmpty()) {
            product.options.find { it.label == optionLabel }?.price ?: product.options.first().price
        } else {
            product.price
        }

    val totalPrice: Int
        get() = unitPrice * quantity
}
