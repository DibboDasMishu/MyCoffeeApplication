// Coffee bean weight selector component.
package com.example.mycoffeeapplication.ui.screens.details

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mycoffeeapplication.data.model.BeanWeight
import com.example.mycoffeeapplication.ui.theme.LightBrown

@Composable
fun WeightSelector(
    selectedWeight: BeanWeight,
    onWeightSelected: (BeanWeight) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        BeanWeight.entries.forEach { weight ->
            val isSelected = selectedWeight == weight
            Button(
                onClick = { onWeightSelected(weight) },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) LightBrown.copy(alpha = 0.15f) else Color.Transparent,
                    contentColor = if (isSelected) LightBrown else Color.Black
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) LightBrown else Color.LightGray
                )
            ) {
                Text(
                    text = weight.label,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
