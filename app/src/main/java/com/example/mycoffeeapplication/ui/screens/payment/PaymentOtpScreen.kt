package com.example.mycoffeeapplication.ui.screens.payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mycoffeeapplication.ui.components.OtpInput
import com.example.mycoffeeapplication.ui.theme.IvoryWhite
import com.example.mycoffeeapplication.ui.theme.LightBrown
import com.example.mycoffeeapplication.utils.formatTaka
import com.example.mycoffeeapplication.viewmodel.CartViewModel
import com.example.mycoffeeapplication.viewmodel.PaymentOtpViewModel

fun maskEmail(email: String): String {
    if (!email.contains("@")) return email
    val parts = email.split("@")
    val name = parts[0]
    val maskedName = if (name.length <= 1) name else name.first() + "******" + name.last()
    return "$maskedName@${parts[1]}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentOtpScreen(
    cartViewModel: CartViewModel = viewModel(),
    paymentOtpViewModel: PaymentOtpViewModel = viewModel(),
    onBack: () -> Unit = {},
    onVerified: () -> Unit = {}
) {
    val email by paymentOtpViewModel.email.collectAsStateWithLifecycle()
    val otpInput by paymentOtpViewModel.otpInput.collectAsStateWithLifecycle()
    val isSending by paymentOtpViewModel.isSending.collectAsStateWithLifecycle()
    val codeSent by paymentOtpViewModel.codeSent.collectAsStateWithLifecycle()
    val verified by paymentOtpViewModel.verified.collectAsStateWithLifecycle()
    val errorMessage by paymentOtpViewModel.errorMessage.collectAsStateWithLifecycle()
    val resendSeconds by paymentOtpViewModel.resendSeconds.collectAsStateWithLifecycle()

    val cartItems by cartViewModel.cartItems.collectAsStateWithLifecycle()
    val subtotal = cartItems.sumOf { it.totalPrice }
    val deliveryCharge = if (cartItems.isNotEmpty()) 60 else 0
    val grandTotal = subtotal + deliveryCharge
    val currentTotal = formatTaka(grandTotal)

    val maskedEmail = remember(email) { maskEmail(email) }

    LaunchedEffect(Unit) {
        paymentOtpViewModel.loadUserEmail()
    }

    LaunchedEffect(email) {
        if (!codeSent && email.isNotBlank()) {
            paymentOtpViewModel.sendCode(currentTotal)
        }
    }

    LaunchedEffect(verified) {
        if (verified) {
            onVerified()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Payment Verification", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFFAFAFA)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Demo payment - no real money is charged",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Total Order Amount", fontSize = 14.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentTotal,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = LightBrown
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    label = { Text("Email Address") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.DarkGray,
                        unfocusedTextColor = Color.DarkGray,
                        disabledTextColor = Color.DarkGray,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White,
                        disabledBorderColor = Color.LightGray,
                        disabledLabelColor = Color.Gray
                    )
                )
                if (email.isNotBlank()) {
                    Text(
                        text = "Code sent to $maskedEmail",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                } else {
                    Text(
                        text = "Please log in again",
                        fontSize = 13.sp,
                        color = Color.Red
                    )
                }
            }

            if (!codeSent) {
                Button(
                    onClick = { paymentOtpViewModel.sendCode(currentTotal) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LightBrown),
                    enabled = !isSending
                ) {
                    Text(
                        text = if (isSending) "Sending code..." else "Send Code",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = IvoryWhite
                    )
                }
            } else {
                Text(
                    text = "Enter the 6-digit verification code sent to your email",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )

                OtpInput(
                    value = otpInput,
                    onValueChange = { paymentOtpViewModel.setOtpInput(it) }
                )

                Button(
                    onClick = { paymentOtpViewModel.verify() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LightBrown),
                    enabled = otpInput.length == 6
                ) {
                    Text(
                        text = "Verify and continue",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = IvoryWhite
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { paymentOtpViewModel.sendCode(currentTotal) },
                        enabled = resendSeconds == 0 && !isSending
                    ) {
                        Text(
                            text = if (resendSeconds > 0) "Resend code in ${resendSeconds}s" else "Resend Code",
                            color = if (resendSeconds == 0) LightBrown else Color.Gray
                        )
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage ?: "",
                    color = if (errorMessage == "Code sent") Color(0xFF4CAF50) else Color.Red,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
