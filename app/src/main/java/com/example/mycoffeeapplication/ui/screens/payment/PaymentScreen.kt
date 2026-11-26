// Screen allowing users to select a payment method and view order summary and total in taka.
package com.example.mycoffeeapplication.ui.screens.payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
fun PaymentScreen(
    paymentViewModel: PaymentViewModel,
    cartItems: List<CartItem>,
    onBackClick: () -> Unit = {},
    onProceedToBkash: () -> Unit = {},
    onDirectSuccess: () -> Unit = {}
) {
    paymentViewModel.setCartItems(cartItems)
    val selectedMethod by paymentViewModel.selectedPaymentMethod.collectAsStateWithLifecycle()
    val subtotal = paymentViewModel.subtotal
    val deliveryCharge = paymentViewModel.deliveryCharge
    val orderTotal = paymentViewModel.orderTotal

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Checkout & Payment", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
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
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Demo payment - no real money is charged",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Text(
                    text = "Order Summary",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        if (cartItems.isEmpty()) {
                            Text(text = "Cart is empty", color = Color.Gray, fontSize = 14.sp)
                        } else {
                            LazyColumn(
                                modifier = Modifier.height(140.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(cartItems) { item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${item.product.name} (${item.optionLabel}) x${item.quantity}",
                                            fontSize = 14.sp,
                                            color = Color.DarkGray,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = formatTaka(item.totalPrice),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.DarkGray
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Delivery", fontSize = 13.sp, color = Color.Gray)
                            Text(text = formatTaka(deliveryCharge.toInt()), fontSize = 13.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Total Amount", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                            Text(text = formatTaka(orderTotal.toInt()), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LightBrown)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Select Payment Method",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(8.dp))

                PaymentMethod.entries.forEach { method ->
                    val isSelected = selectedMethod == method
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isSelected) LightBrown.copy(alpha = 0.1f) else Color.White),
                        onClick = { paymentViewModel.setPaymentMethod(method) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { paymentViewModel.setPaymentMethod(method) },
                                colors = RadioButtonDefaults.colors(selectedColor = LightBrown)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (method) {
                                    PaymentMethod.BKASH -> "bKash (Recommended)"
                                    PaymentMethod.NAGAD -> "Nagad"
                                    PaymentMethod.CASH_ON_DELIVERY -> "Cash on Delivery"
                                    PaymentMethod.CARD -> "Card"
                                },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    when (selectedMethod) {
                        PaymentMethod.BKASH -> onProceedToBkash()
                        PaymentMethod.NAGAD, PaymentMethod.CASH_ON_DELIVERY, PaymentMethod.CARD -> onDirectSuccess()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LightBrown)
            ) {
                Text(
                    text = when (selectedMethod) {
                        PaymentMethod.BKASH -> "Proceed to bKash"
                        PaymentMethod.CARD -> "Proceed to Card"
                        else -> "Confirm Order"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = IvoryWhite
                )
            }
        }
    }
}
