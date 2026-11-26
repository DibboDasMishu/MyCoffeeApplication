// Screen displaying bookmarked/favorite coffee products.
package com.example.mycoffeeapplication.ui.screens.bookmark

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycoffeeapplication.data.repository.ProductRepository
import com.example.mycoffeeapplication.data.model.Product
import com.example.mycoffeeapplication.ui.components.navbar.BottomNavBar
import com.example.mycoffeeapplication.ui.screens.home.ProductGrid

@Composable
fun BookmarkScreen(
    bookmarkedIds: Set<Int>,
    onProductClick: (Product) -> Unit,
    onBookmarkClick: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
    currentTab: String,
    onTabSelected: (String) -> Unit,
    cartCount: Int
) {
    val productRepo = remember { ProductRepository() }
    val bookmarkedProducts = productRepo.getProducts().filter { bookmarkedIds.contains(it.id) }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                currentTab = currentTab,
                cartCount = cartCount,
                onTabSelected = onTabSelected
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Favorite Coffees",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (bookmarkedProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "❤️", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "No favorites yet", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Tap the heart icon on any coffee to save it here.", fontSize = 14.sp, color = Color.DarkGray)
                    }
                }
            } else {
                ProductGrid(
                    products = bookmarkedProducts,
                    modifier = Modifier.fillMaxSize(),
                    bookmarkedIds = bookmarkedIds,
                    onProductClick = onProductClick,
                    onBookmarkClick = onBookmarkClick,
                    onAddToCart = onAddToCart
                )
            }
        }
    }
}
