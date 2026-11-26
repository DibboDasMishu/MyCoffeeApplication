// Screen for verifying email using OTP code during signup.
package com.example.mycoffeeapplication.ui.screens.auth

import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycoffeeapplication.data.local.OtpManager
import com.example.mycoffeeapplication.data.local.UserManager
import com.example.mycoffeeapplication.ui.components.AuthScaffold
import com.example.mycoffeeapplication.ui.components.OtpInput
import com.example.mycoffeeapplication.ui.components.PrimaryButton
import com.example.mycoffeeapplication.ui.theme.Espresso
import com.example.mycoffeeapplication.ui.theme.Mocha
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun OtpScreen(
    name: String,
    email: String,
    password: String,
    onBack: () -> Unit,
    onVerified: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var otp by remember { mutableStateOf("") }
    var resending by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(60) }
    var timerKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(timerKey) {
        secondsLeft = 60
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    AuthScaffold(
        title = "Verify Email",
        subtitle = "Enter the 6 digit code we emailed you"
    ) {

        Text(
            text = "Code sent to",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            text = email,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Espresso,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OtpInput(value = otp, onValueChange = { otp = it })

        Spacer(modifier = Modifier.height(28.dp))

        PrimaryButton(text = "VERIFY") {
            val cleanEmail = email.trim().lowercase()
            val cleanPassword = password.trim()
            val cleanName = name.trim()
            if (otp.length < 6) {
                Toast.makeText(context, "Enter the 6 digit code", Toast.LENGTH_SHORT).show()
            } else if (OtpManager.verify(otp)) {
                scope.launch {
                    val userRepository = com.example.mycoffeeapplication.data.repository.UserRepository(context)
                    val (saved, errorMsg) = userRepository.saveUser(cleanName, cleanEmail, cleanPassword)
                    if (saved) {
                        Toast.makeText(context, "Email verified & account saved!", Toast.LENGTH_SHORT).show()
                        onVerified()
                    } else {
                        Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Wrong or expired code", Toast.LENGTH_SHORT).show()
                otp = ""
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            enabled = secondsLeft == 0 && !resending,
            onClick = {
                resending = true
                scope.launch {
                    val (sent, resultMessage) = OtpManager.sendOtp(email, name)
                    resending = false
                    if (sent) {
                        otp = ""
                        timerKey++
                        if (resultMessage.startsWith("DEV_OTP:")) {
                            val devOtp = resultMessage.removePrefix("DEV_OTP:").substringBefore(' ')
                            Toast.makeText(context, "New Verification Code: $devOtp", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "New code sent to $email", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Failed to send code:\n$resultMessage", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = if (secondsLeft > 0) "Resend code in ${secondsLeft}s" else "Resend code",
                color = Mocha
            )
        }

        TextButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Wrong email? Go back", color = Color.Gray)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OtpScreenPreview() {
    MaterialTheme {
        OtpScreen(name = "Sam", email = "sam@example.com", password = "password", onBack = {}, onVerified = {})
    }
}
