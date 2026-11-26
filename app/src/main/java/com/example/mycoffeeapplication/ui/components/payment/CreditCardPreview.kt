// 3D flipping Credit Card preview component (front and back views).
package com.example.mycoffeeapplication.ui.components.payment

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CreditCardPreview(
    cardNumber: String,
    cardholderName: String,
    expiryDate: String,
    cvc: String,
    cardType: String,
    isCvcFocused: Boolean,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isCvcFocused) 180f else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "cardFlip"
    )

    val cardBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF2B1A12), // Espresso
            Color(0xFF6B3F1D), // Dark Roast
            Color(0xFFC67C4E)  // Caramel
        ),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1000f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.586f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
    ) {
        if (rotation <= 90f) {
            // FRONT VIEW
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(cardBrush)
                        .padding(20.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.05f),
                            radius = size.width * 0.6f,
                            center = Offset(size.width * 0.8f, size.height * 0.2f)
                        )
                    }

                    Row(
                        modifier = Modifier.align(Alignment.TopEnd),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BeanShape(modifier = Modifier.size(24.dp))
                        BeanShape(modifier = Modifier.size(20.dp))
                    }

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MyCoffee",
                                color = Color(0xFFF6EFE9), // Cream
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                            ContactlessIcon(modifier = Modifier.size(32.dp))
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            CardChip(modifier = Modifier.size(width = 44.dp, height = 34.dp))

                            val displayNum = cardNumber.ifBlank { "•••• •••• •••• ••••" }
                            Text(
                                text = displayNum,
                                color = Color(0xFFF6EFE9),
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "CARDHOLDER",
                                    color = Color(0xFFF6EFE9).copy(alpha = 0.7f),
                                    fontSize = 9.sp,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = cardholderName.uppercase().ifBlank { "FULL NAME" },
                                    color = Color(0xFFF6EFE9),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "EXPIRES",
                                    color = Color(0xFFF6EFE9).copy(alpha = 0.7f),
                                    fontSize = 9.sp,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = expiryDate.ifBlank { "MM/YY" },
                                    color = Color(0xFFF6EFE9),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            NetworkLogo(cardType = cardType)
                        }
                    }
                }
            }
        } else {
            // BACK VIEW (flipped)
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(cardBrush)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .background(Color(0xFF1A0F0A))
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                        ) {
                            Text(
                                text = "Authorized Signature - Not Transferable",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 9.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .background(Color(0xFFEFEBE9), RoundedCornerShape(4.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(36.dp)
                                        .background(Color.White, RoundedCornerShape(4.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val maskedCvc = if (cvc.isNotBlank()) "•••".take(cvc.length) else "•••"
                                    Text(
                                        text = maskedCvc,
                                        color = Color.DarkGray,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Issued by MyCoffee Bank • For Demo Use Only",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 9.sp,
                            modifier = Modifier
                                .padding(horizontal = 24.dp, vertical = 16.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }
}
