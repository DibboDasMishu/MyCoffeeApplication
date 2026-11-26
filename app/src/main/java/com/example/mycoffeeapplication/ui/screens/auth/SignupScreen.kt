package com.example.mycoffeeapplication.ui.screens.auth

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.mycoffeeapplication.data.local.OtpManager
import com.example.mycoffeeapplication.ui.components.AuthField
import com.example.mycoffeeapplication.ui.components.AuthScaffold
import com.example.mycoffeeapplication.ui.components.PasswordSuggestion
import com.example.mycoffeeapplication.ui.components.PrimaryButton
import com.example.mycoffeeapplication.ui.theme.Mocha
import com.example.mycoffeeapplication.utils.isPasswordValid
import kotlinx.coroutines.launch

@Composable
fun SignupScreen(
    onLoginClick: () -> Unit,
    onOtpSent: (name: String, email: String, password: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }

    AuthScaffold(
        title = "Create Account",
        subtitle = "Join the coffee lovers club"
    ) {

        AuthField(
            value = name,
            onValueChange = { name = it },
            label = "Full Name",
            icon = Icons.Default.Person
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthField(
            value = email,
            onValueChange = { email = it },
            label = "Email Address",
            icon = Icons.Default.Email,
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(14.dp))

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

        PasswordSuggestion(password)

        Spacer(modifier = Modifier.height(26.dp))

        PrimaryButton(text = "SEND VERIFICATION CODE", loading = loading) {
            val cleanEmail = email.trim().lowercase()
            val cleanPassword = password.trim()
            val cleanName = name.trim()

            when {
                cleanName.isBlank() || cleanEmail.isBlank() || cleanPassword.isBlank() ->
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()

                !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() ->
                    Toast.makeText(context, "Enter a valid email", Toast.LENGTH_SHORT).show()

                !isPasswordValid(password) ->
                    Toast.makeText(context, "Please meet all password requirements", Toast.LENGTH_SHORT).show()

                else -> {
                    loading = true
                    scope.launch {
                        val userRepo = com.example.mycoffeeapplication.data.repository.UserRepository(context)
                        val existingUser = userRepo.getUserByEmail(cleanEmail)
                        if (existingUser != null) {
                            loading = false
                            Toast.makeText(context, "An account with this email already exists", Toast.LENGTH_SHORT).show()
                        } else {
                            val (sent, resultMessage) = OtpManager.sendOtp(cleanEmail, cleanName)
                            loading = false
                            if (sent) {
                                Toast.makeText(
                                    context,
                                    "Verification code sent to $cleanEmail!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                onOtpSent(cleanName, cleanEmail, cleanPassword)
                            } else {
                                Toast.makeText(
                                    context,
                                    "Email Failed:\n$resultMessage",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            onClick = onLoginClick,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Already have an account? Login", color = Mocha)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignupScreenPreview() {
    MaterialTheme { SignupScreen(onLoginClick = {}, onOtpSent = { _, _, _ -> }) }
}
