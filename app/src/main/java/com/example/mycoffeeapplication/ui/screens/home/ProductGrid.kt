package com.example.mycoffeeapplication.ui.screens.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mycoffeeapplication.R
import com.example.mycoffeeapplication.data.model.Product
import com.example.mycoffeeapplication.ui.components.ProductCard

@Composable
fun ProductGrid(
    products: List<Product>,
    modifier: Modifier = Modifier,
    bookmarkedIds: Set<Int> = emptySet(),
    onProductClick: (Product) -> Unit = {},
    onBookmarkClick: (Int) -> Unit = {},
    onAddToCart: (Product) -> Unit = {},
    topContent: @Composable () -> Unit = {},
    bottomContent: @Composable () -> Unit = {}
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            topContent()
        }
        items(products.chunked(2)) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                for (product in rowItems) {
                    ProductCard(
                        product = product,
                        modifier = Modifier.weight(1f),
                        isBookmarked = bookmarkedIds.contains(product.id),
                        onClick = { onProductClick(product) },
                        onBookmarkClick = { onBookmarkClick(product.id) },
                        onAddToCart = { onAddToCart(product) }
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        item {
            bottomContent()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProductGridPreview() {
    val sampleProducts = listOf(
        Product(1, "Arabica", "Smooth", 350, R.drawable.bean_photo_arabica),
        Product(2, "Robusta", "Strong", 300, R.drawable.bean_photo_robusta),
        Product(3, "Colombian", "Rich", 450, R.drawable.bean_photo_colombian),
        Product(4, "Santos", "Classic", 400, R.drawable.bean_photo_santos),
    )
    ProductGrid(products = sampleProducts)
}
