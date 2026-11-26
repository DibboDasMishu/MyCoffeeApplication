package com.example.mycoffeeapplication.ui.screens.home

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun HomeCategoryList(
    selectedCategory: String = "All",
    onCategorySelected: (String) -> Unit = {},
) {
    val categories = listOf("All", "Arabica", "Robusta", "Liberica", "Yirgacheffe", "Colombian", "Santos", "Sumatra", "Cakes")

    LazyRow(
        modifier = Modifier.padding(vertical = 16.dp),
    ) {
        items(categories) { category ->
            val isSelected = category.equals(selectedCategory, ignoreCase = true)
            CategoryChip(
                text = category,
                isSelected = isSelected,
            ) {
                onCategorySelected(category)
            }
        }
    }
}

@Preview
@Composable
fun HomeCategoryListPreview() {
    HomeCategoryList()
}
