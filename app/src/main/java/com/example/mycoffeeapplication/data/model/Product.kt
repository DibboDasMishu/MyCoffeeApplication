// Represents a product (coffee bean or cake) with pricing, ratings, and details.
package com.example.mycoffeeapplication.data.model

enum class ProductCategory {
    BEANS, CAKES
}

data class ProductOption(
    val label: String,
    val price: Int
)

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val price: Int, // 250g price for beans, or 1lb price for cakes
    val imageRes: Int,
    val longDescription: String = "A premium quality selection, carefully crafted to perfection to deliver an exceptional taste and aroma.",
    val rating: Double = 4.8,
    val reviewCount: Int = 230,
    val category: ProductCategory = ProductCategory.BEANS,
    val prices: Map<BeanWeight, Int> = mapOf(
        BeanWeight.G250 to price,
        BeanWeight.G500 to (price * 2),
        BeanWeight.KG1 to (price * 4)
    ),
    val options: List<ProductOption> = emptyList()
)
