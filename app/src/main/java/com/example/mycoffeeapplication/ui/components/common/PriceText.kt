// Formatted price display component.
package com.example.mycoffeeapplication.ui.components.common

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.mycoffeeapplication.utils.formatTaka
import com.example.mycoffeeapplication.ui.theme.LightBrown

@Composable
fun PriceText(
    price: Int,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 20.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    color: Color = LightBrown
) {
    Text(
        text = formatTaka(price),
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = color,
        modifier = modifier
    )
}
