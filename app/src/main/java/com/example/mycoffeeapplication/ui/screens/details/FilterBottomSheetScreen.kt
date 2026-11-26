package com.example.mycoffeeapplication.ui.screens.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycoffeeapplication.ui.theme.IvoryWhite
import com.example.mycoffeeapplication.ui.theme.LightBrown

@Composable
fun FilterBottomSheetScreen(
    initialPriceRange: ClosedFloatingPointRange<Float>,
    initialSort: String,
    onApply: (ClosedFloatingPointRange<Float>, String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val priceRange by remember { mutableStateOf(initialPriceRange) }
    var selectedSort by remember { mutableStateOf(initialSort) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Filter & Sort", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            TextButton(onClick = onDismiss) {
                Text(text = "Close", color = LightBrown)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Sort By", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = IvoryWhite)
        Spacer(modifier = Modifier.height(8.dp))
        val sorts = listOf("Default", "Price: Low to High", "Price: High to Low")
        sorts.forEach { sort ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedSort = sort }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedSort == sort,
                    onClick = { selectedSort = sort }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = sort, color = Color.White)
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { onApply(priceRange, selectedSort) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = LightBrown),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "Apply Filters", color = IvoryWhite)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onReset,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "Reset", color = IvoryWhite)
        }
    }
}
