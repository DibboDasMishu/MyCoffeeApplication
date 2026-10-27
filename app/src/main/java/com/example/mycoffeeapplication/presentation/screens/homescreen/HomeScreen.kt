package com.example.mycoffeeapplication.presentation.screens.homescreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycoffeeapplication.R
import com.example.mycoffeeapplication.domain.model.Product
import com.example.mycoffeeapplication.presentation.components.MyBottomNavbar
import com.example.mycoffeeapplication.presentation.theme.IvoryWhite

@Composable
fun HomeScreen(
    onProductClick: (Product) -> Unit = {},
    onAddToCart: (Product) -> Unit = {},
    currentScreen: String = "home",
    onTabSelected: (String) -> Unit = {}
) {
    val location = "14 Shobuj Bagicha,Kalibari Road,Sylhet"
    val allProducts = listOf(
        Product(
            id = 1,
            name = "Arabica",
            description = "Smooth and aromatic",
            price = 350,
            imageRes = R.drawable.bean_photo_arabica,
            longDescription = "High-altitude Arabica beans offering a smooth, aromatic cup with delicate acidity, sweet caramel undertones, and a refined finish.",
            rating = 4.9,
            reviewCount = 310
        ),
        Product(
            id = 2,
            name = "Robusta",
            description = "Strong and bold",
            price = 300,
            imageRes = R.drawable.bean_photo_robusta,
            longDescription = "Robust and bold beans with high caffeine content, deep earthy notes, and a thick, dark crema ideal for an energizing espresso.",
            rating = 4.7,
            reviewCount = 180
        ),
        Product(
            id = 3,
            name = "Liberica",
            description = "Rare with woody notes",
            price = 450,
            imageRes = R.drawable.bean_photo_liberica,
            longDescription = "A rare and distinctive bean featuring unique floral and woody aromas with a bold, smoky finish for adventurous coffee lovers.",
            rating = 4.6,
            reviewCount = 95
        ),
        Product(
            id = 4,
            name = "Ethiopian Yirgacheffe",
            description = "Floral and fruity",
            price = 450,
            imageRes = R.drawable.bean_photo_yirgacheffe,
            longDescription = "Renowned for its bright acidity, complex floral bouquet, and distinct jasmine and citrus tasting notes. A world-class single origin.",
            rating = 4.9,
            reviewCount = 420
        ),
        Product(
            id = 5,
            name = "Colombian Supremo",
            description = "Rich and well balanced",
            price = 400,
            imageRes = R.drawable.bean_photo_colombian,
            longDescription = "Well-balanced Colombian coffee boasting a rich body, medium acidity, and subtle nutty-chocolate sweetness in every sip.",
            rating = 4.8,
            reviewCount = 275
        ),
        Product(
            id = 6,
            name = "Brazilian Santos",
            description = "Nutty with chocolate notes",
            price = 350,
            imageRes = R.drawable.bean_photo_santos,
            longDescription = "Smooth, low-acidity Brazilian coffee with prominent nutty flavors and a sweet chocolate finish. Perfect for daily brewing.",
            rating = 4.7,
            reviewCount = 190
        ),
        Product(
            id = 7,
            name = "Sumatra Mandheling",
            description = "Earthy and full bodied",
            price = 400,
            imageRes = R.drawable.bean_photo_sumatra,
            longDescription = "Heavy-bodied Indonesian coffee known for its low acidity, earthy herbal notes, and syrupy texture that lingers delightfully.",
            rating = 4.8,
            reviewCount = 215
        ),
    )

    var selectedCategory by remember { mutableStateOf("All Coffees") }

    val products = if (selectedCategory == "All Coffees") {
        allProducts
    } else {
        allProducts.filter {
            it.name.contains(selectedCategory, ignoreCase = true) ||
            it.description.contains(selectedCategory, ignoreCase = true)
        }
    }

    Scaffold(
        bottomBar = {
            MyBottomNavbar(
                currentScreen = currentScreen,
                onTabSelected = onTabSelected
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction = 1f / 3f)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(color = 0xFF303030),
                                Color(color = 0xFF1F1F1F),
                                Color(color = 0xFF121212),
                            ),
                        ),
                    ),
            )

            ProductGrid(
                products = products,
                modifier = Modifier.fillMaxSize(),
                onProductClick = onProductClick,
                onAddToCart = onAddToCart,
                topContent = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 16.dp),
                    ) {
                        Text(
                            text = "Location",
                            color = IvoryWhite,
                            fontSize = 16.sp,
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = location,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                            )

                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "change Location",
                                tint = Color.White,
                            )
                        }
                        Spacer(modifier = Modifier.height(30.dp))
                        MySearchBar()
                        Spacer(modifier = Modifier.height(24.dp))

                        Image(
                            painter = painterResource(id = R.drawable.banner_1),
                            contentDescription = "Fresh beans 20% OFF promo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1308f / 560f),
                        )

                        HomeScreenCategories(
                            selectedCategory = selectedCategory,
                            onCategorySelected = { category ->
                                selectedCategory = category
                            },
                        )
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
