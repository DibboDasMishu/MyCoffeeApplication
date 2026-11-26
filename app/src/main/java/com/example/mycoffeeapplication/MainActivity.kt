// Main entry point activity for the application.
package com.example.mycoffeeapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mycoffeeapplication.navigation.AppNavGraph
import com.example.mycoffeeapplication.ui.theme.MyCoffeeApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyCoffeeApplicationTheme {
                AppNavGraph()
            }
        }
    }
}
