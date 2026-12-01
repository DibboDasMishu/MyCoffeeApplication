// Main entry point activity for the application.
package com.example.mycoffeeapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mycoffeeapplication.navigation.AppNavGraph
import com.example.mycoffeeapplication.ui.theme.MyCoffeeApplicationTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            Log.e("FirestoreSync", "FirebaseApp init error", e)
        }

        try {
            if (FirebaseAuth.getInstance().currentUser == null) {
                FirebaseAuth.getInstance().signInAnonymously()
                    .addOnCompleteListener { task ->
                        if (!task.isSuccessful) {
                            Log.e("FirestoreSync", "Anonymous sign-in failed", task.exception)
                        }
                    }
            }
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Anonymous sign-in error", e)
        }

        setContent {
            MyCoffeeApplicationTheme {
                AppNavGraph()
            }
        }
    }
}
