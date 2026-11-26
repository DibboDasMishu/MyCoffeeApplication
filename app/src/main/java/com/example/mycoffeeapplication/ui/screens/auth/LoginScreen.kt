package com.example.mycoffeeapplication.ui.screens.auth

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycoffeeapplication.data.local.UserManager
import com.example.mycoffeeapplication.ui.components.AuthField
import com.example.mycoffeeapplication.ui.components.AuthScaffold
import com.example.mycoffeeapplication.ui.components.PrimaryButton
import com.example.mycoffeeapplication.ui.theme.Mocha

import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onSignupClick: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    var email by remember { mutableStateOf(UserManager.getSavedEmail(context)) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    AuthScaffold(
        title = "Welcome Back",
        subtitle = "Your coffee is waiting for you"
    ) {

        AuthField(
            value = email,
            onValueChange = { email = it },
            label = "Email Address",
            icon = Icons.Default.Email,
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            icon = Icons.Default.Lock,
            keyboardType = KeyboardType.Password,
            visualTransformation =
                if (showPassword) VisualTransformation.None
                else PasswordVisualTransformation(),
            trailing = {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(if (showPassword) "HIDE" else "SHOW", color = Mocha, fontSize = 12.sp)
                }
            }
        )

        Spacer(modifier = Modifier.height(26.dp))

        PrimaryButton(text = "LOGIN") {
            val cleanEmail = email.trim().lowercase()
            val cleanPassword = password.trim()
            if (cleanEmail.isBlank() || cleanPassword.isBlank()) {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                Toast.makeText(context, "Enter a valid email", Toast.LENGTH_SHORT).show()
            } else {
                scope.launch {
                    val userRepository = com.example.mycoffeeapplication.data.repository.UserRepository(context)
                    val (success, errorMsg) = userRepository.validateLoginWithDetails(cleanEmail, cleanPassword)
                    if (success) {
                        Toast.makeText(context, "Login successful!", Toast.LENGTH_SHORT).show()
                        onLoginSuccess()
                    } else {
                        Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            onClick = onSignupClick,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Don't have an account? Sign Up", color = Mocha)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    MaterialTheme { LoginScreen(onSignupClick = {}, onLoginSuccess = {}) }
}
