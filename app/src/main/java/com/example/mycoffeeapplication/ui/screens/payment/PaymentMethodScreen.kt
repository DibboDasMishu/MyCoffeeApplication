package com.example.mycoffeeapplication.ui.screens.payment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mycoffeeapplication.data.model.CartItem
import com.example.mycoffeeapplication.data.model.PaymentMethod
import com.example.mycoffeeapplication.ui.theme.IvoryWhite
import com.example.mycoffeeapplication.ui.theme.LightBrown
import com.example.mycoffeeapplication.utils.formatTaka
import com.example.mycoffeeapplication.viewmodel.PaymentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodScreen(
    paymentViewModel: PaymentViewModel,
    cartItems: List<CartItem>,
    deliveryAddress: String,
    onBack: () -> Unit,
    onProceedBkash: () -> Unit,
    onProceedCard: () -> Unit,
    onOrderPlaced: (transactionId: String, paymentMethod: String, amount: Double) -> Unit
) {
    paymentViewModel.setCartItems(cartItems)
    val selectedMethod by paymentViewModel.selectedPaymentMethod.collectAsStateWithLifecycle()
    val orderTotal = paymentViewModel.orderTotal

    var showCodConfirmation by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Choose payment method", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.DarkGray) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (showCodConfirmation) showCodConfirmation = false else onBack()
                    }) {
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
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                            text = formatTaka(orderTotal.toInt()),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = LightBrown
                        )
                    }
                }

                if (!showCodConfirmation) {
                    Text(
                        text = "Select Payment Method",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )

                    PaymentMethodCard(
                        title = "bKash",
                        subtitle = "Fast & secure mobile banking",
                        isSelected = selectedMethod == PaymentMethod.BKASH,
                        onClick = { paymentViewModel.setPaymentMethod(PaymentMethod.BKASH) },
                        logo = { BkashLogo() }
                    )

                    PaymentMethodCard(
                        title = "Card",
                        subtitle = "Pay with debit or credit card",
                        isSelected = selectedMethod == PaymentMethod.CARD,
                        onClick = { paymentViewModel.setPaymentMethod(PaymentMethod.CARD) },
                        logo = { CardLogo() }
                    )

                    PaymentMethodCard(
                        title = "Cash on Delivery",
                        subtitle = "Pay when you receive your order",
                        isSelected = selectedMethod == PaymentMethod.CASH_ON_DELIVERY,
                        onClick = { paymentViewModel.setPaymentMethod(PaymentMethod.CASH_ON_DELIVERY) },
                        logo = { CodLogo() }
                    )
                } else {
                    Text(
                        text = "Order Confirmation",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RowInfoMethod(label = "Payment Method", value = "Cash on Delivery")
                            RowInfoMethod(label = "Total Amount", value = formatTaka(orderTotal.toInt()))
                            Column {
                                Text(text = "Delivery Address", color = Color.Gray, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = deliveryAddress.ifBlank { "Standard Delivery Address" },
                                    color = Color.DarkGray,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (!showCodConfirmation) {
                        when (selectedMethod) {
                            PaymentMethod.BKASH -> onProceedBkash()
                            PaymentMethod.CARD -> onProceedCard()
                            else -> showCodConfirmation = true
                        }
                    } else {
                        onOrderPlaced("N/A", "Cash on Delivery", orderTotal)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LightBrown)
            ) {
                Text(
                    text = if (!showCodConfirmation) "Continue" else "Place Order",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = IvoryWhite
                )
            }
        }
    }
}

@Composable
fun PaymentMethodCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    logo: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = if (isSelected) BorderStroke(2.dp, BkashPink) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                logo()
                Column {
                    Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = subtitle, fontSize = 13.sp, color = Color.Gray)
                }
            }
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = BkashPink)
            )
        }
    }
}

@Composable
fun BkashLogo() {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(BkashPink),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "b",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp
        )
    }
}

@Composable
fun CardLogo() {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(LightBrown),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "CARD",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

@Composable
fun CodLogo() {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(LightBrown.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "COD",
            color = LightBrown,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun RowInfoMethod(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray, fontSize = 14.sp)
        Text(text = value, color = Color.DarkGray, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}
