package com.example.mycoffeeapplication.ui.screens.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.mycoffeeapplication.data.model.Product

@Composable
fun HomeScreen(
    location: String = "14 Shobuj Bagicha,Kalibari Road,Sylhet",
    onLocationClick: () -> Unit = {},
    searchQuery: String = "",
    onQueryChange: (String) -> Unit = {},
    hasActiveFilter: Boolean = false,
    onFilterClick: () -> Unit = {},
    selectedCategory: String = "All",
    onCategorySelected: (String) -> Unit = {},
    bookmarkedIds: Set<Int> = emptySet(),
    onBookmarkClick: (Int) -> Unit = {},
    onProductClick: (Product) -> Unit = {},
    onAddToCart: (Product) -> Unit = {},
    priceRange: ClosedFloatingPointRange<Float> = 0f..5000f,
    sortOption: String = "Default",
    currentScreen: String = "home",
    onTabSelected: (String) -> Unit = {},
    cartCount: Int = 0,
    onClearFilters: () -> Unit = {}
) {
    var query by rememberSaveable { mutableStateOf(searchQuery) }

    LaunchedEffect(searchQuery) {
        query = searchQuery
    }

    val handleQueryChange: (String) -> Unit = { newQuery ->
        query = newQuery
        onQueryChange(newQuery)
    }

    FilteredHomeScreen(
        location = location,
        onLocationClick = onLocationClick,
        searchQuery = query,
        onQueryChange = handleQueryChange,
        hasActiveFilter = hasActiveFilter,
        onFilterClick = onFilterClick,
        selectedCategory = selectedCategory,
        onCategorySelected = onCategorySelected,
        bookmarkedIds = bookmarkedIds,
        onBookmarkClick = onBookmarkClick,
        onProductClick = onProductClick,
        onAddToCart = onAddToCart,
        priceRange = priceRange,
        sortOption = sortOption,
        currentTab = currentScreen,
        onTabSelected = onTabSelected,
        cartCount = cartCount,
        onClearFilters = {
            query = ""
            onClearFilters()
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
