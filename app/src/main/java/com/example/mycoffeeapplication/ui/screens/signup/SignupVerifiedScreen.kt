package com.example.mycoffeeapplication.ui.screens.signup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycoffeeapplication.ui.theme.Cream
import com.example.mycoffeeapplication.ui.theme.Espresso

@Composable
fun SignupVerifiedScreen(name: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "🎉", fontSize = 80.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Welcome, $name!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Espresso
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your email is verified. Coffee menu coming next ☕",
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}
