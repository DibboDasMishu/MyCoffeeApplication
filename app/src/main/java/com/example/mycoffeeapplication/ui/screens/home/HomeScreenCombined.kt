package com.example.mycoffeeapplication.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycoffeeapplication.R
import com.example.mycoffeeapplication.data.repository.ProductRepository
import com.example.mycoffeeapplication.data.model.Product
import com.example.mycoffeeapplication.ui.components.BottomNavBar
import com.example.mycoffeeapplication.ui.theme.IvoryWhite
import com.example.mycoffeeapplication.ui.theme.LightBrown

@Composable
fun HomeScreenCombined(
    location: String,
    onLocationClick: () -> Unit,
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    hasActiveFilter: Boolean,
    onFilterClick: () -> Unit,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    bookmarkedIds: Set<Int>,
    onBookmarkClick: (Int) -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    priceRange: ClosedFloatingPointRange<Float>,
    sortOption: String,
    currentTab: String,
    onTabSelected: (String) -> Unit,
    cartCount: Int,
    onClearFilters: () -> Unit
) {
    val productRepo = remember { ProductRepository() }
    val filteredProducts = remember(selectedCategory, searchQuery, priceRange, sortOption) {
        var list = productRepo.getProducts().filter { product ->
            val matchesCategory = selectedCategory.equals("All", ignoreCase = true) ||
                    product.name.equals(selectedCategory, ignoreCase = true) ||
                    product.description.contains(selectedCategory, ignoreCase = true) ||
                    product.longDescription.contains(selectedCategory, ignoreCase = true)

            val matchesSearch = searchQuery.isBlank() ||
                    product.name.contains(searchQuery.trim(), ignoreCase = true) ||
                    product.description.contains(searchQuery.trim(), ignoreCase = true) ||
                    product.longDescription.contains(searchQuery.trim(), ignoreCase = true)

            val matchesPrice = product.price.toFloat() in priceRange

            matchesCategory && matchesSearch && matchesPrice
        }

        list = when (sortOption) {
            "Price: Low to High" -> list.sortedBy { it.price }
            "Price: High to Low" -> list.sortedByDescending { it.price }
            else -> list
        }
        list
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                currentTab = currentTab,
                cartCount = cartCount,
                onTabSelected = onTabSelected
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction = 0.35f)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF303030),
                                Color(0xFF1F1F1F),
                                Color(0xFF121212)
                            )
                        )
                    )
            )

            if (filteredProducts.isEmpty()) {
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        ) {
                            Text(text = "Location", color = IvoryWhite, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onLocationClick() }
                            ) {
                                Text(
                                    text = location,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Change Location",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            MySearchBar(
                                query = searchQuery,
                                onQueryChange = onQueryChange,
                                hasActiveFilter = hasActiveFilter,
                                onFilterClick = onFilterClick
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            Image(
                                painter = painterResource(id = R.drawable.banner_1),
                                contentDescription = "Promo banner",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1308f / 560f)
                            )

                            HomeScreenCategories(
                                selectedCategory = selectedCategory,
                                onCategorySelected = onCategorySelected
                            )
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(40.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "☕", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Not available",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) "“$searchQuery” is not available" else "No coffee beans match your search or filter",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = onClearFilters,
                                colors = ButtonDefaults.buttonColors(containerColor = LightBrown),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = "Clear filters", color = IvoryWhite)
                            }
                        }
                    }
                }
            } else {
                ProductGrid(
                    products = filteredProducts,
                    modifier = Modifier.fillMaxSize(),
                    bookmarkedIds = bookmarkedIds,
                    onProductClick = onProductClick,
                    onBookmarkClick = onBookmarkClick,
                    onAddToCart = onAddToCart,
                    topContent = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 16.dp)
                        ) {
                            Text(text = "Location", color = IvoryWhite, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onLocationClick() }
                            ) {
                                Text(
                                    text = location,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Change Location",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            MySearchBar(
                                query = searchQuery,
                                onQueryChange = onQueryChange,
                                hasActiveFilter = hasActiveFilter,
                                onFilterClick = onFilterClick
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            Image(
                                painter = painterResource(id = R.drawable.banner_1),
                                contentDescription = "Promo banner",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1308f / 560f)
                            )

                            HomeScreenCategories(
                                selectedCategory = selectedCategory,
                                onCategorySelected = onCategorySelected
                            )
                        }
                    },
                    bottomContent = {
                        Spacer(modifier = Modifier.height(30.dp))
                    }
                )
            }
        }
    }
}
