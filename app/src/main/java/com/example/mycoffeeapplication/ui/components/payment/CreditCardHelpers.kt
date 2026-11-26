// Payment card drawing helpers (bean shape, chip, contactless icon, network logo).
package com.example.mycoffeeapplication.ui.components.payment

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BeanShape(modifier: Modifier = Modifier, color: Color = Color.White.copy(alpha = 0.15f)) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val path = Path().apply {
            moveTo(width * 0.5f, 0f)
            cubicTo(width * 0.9f, 0f, width, height * 0.3f, width, height * 0.5f)
            cubicTo(width, height * 0.8f, width * 0.8f, height, width * 0.5f, height)
            cubicTo(width * 0.2f, height, 0f, height * 0.8f, 0f, height * 0.5f)
            cubicTo(0f, height * 0.3f, width * 0.1f, 0f, width * 0.5f, 0f)
            close()
        }
        drawPath(path = path, color = color)
        val slitPath = Path().apply {
            moveTo(width * 0.5f, height * 0.2f)
            quadraticBezierTo(width * 0.4f, height * 0.5f, width * 0.5f, height * 0.8f)
        }
        drawPath(path = slitPath, color = color.copy(alpha = 0.4f), style = Stroke(width = 2f))
    }
}

@Composable
fun CardChip(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val rectColor = Color(0xFFFFD700).copy(alpha = 0.85f)
        val lineColor = Color(0xFFB8860B)

        drawRoundRect(
            color = rectColor,
            size = size,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
        )
        drawLine(lineColor, Offset(width * 0.33f, 0f), Offset(width * 0.33f, height), strokeWidth = 1.5f)
        drawLine(lineColor, Offset(width * 0.66f, 0f), Offset(width * 0.66f, height), strokeWidth = 1.5f)
        drawLine(lineColor, Offset(0f, height * 0.5f), Offset(width, height * 0.5f), strokeWidth = 1.5f)
    }
}

@Composable
fun ContactlessIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width, size.height * 0.5f)
        val stroke = Stroke(width = 2f)
        drawArc(
            color = Color.White.copy(alpha = 0.7f),
            startAngle = -60f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(center.x - 24f, center.y - 24f),
            size = Size(48f, 48f),
            style = stroke
        )
        drawArc(
            color = Color.White.copy(alpha = 0.7f),
            startAngle = -60f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(center.x - 16f, center.y - 16f),
            size = Size(32f, 32f),
            style = stroke
        )
        drawArc(
            color = Color.White.copy(alpha = 0.7f),
            startAngle = -60f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(center.x - 8f, center.y - 8f),
            size = Size(16f, 16f),
            style = stroke
        )
    }
}

@Composable
fun NetworkLogo(cardType: String, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = cardType,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        modifier = modifier
    ) { type ->
        when (type) {
            "Visa" -> {
                Text(
                    text = "VISA",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 2.sp
                )
            }
            "Mastercard" -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy((-10).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Canvas(modifier = Modifier.size(24.dp)) {
                        drawCircle(color = Color(0xFFEB001B).copy(alpha = 0.9f), radius = size.width * 0.5f, center = Offset(size.width * 0.5f, size.height * 0.5f))
                    }
                    Canvas(modifier = Modifier.size(24.dp)) {
                        drawCircle(color = Color(0xFFF79E1B).copy(alpha = 0.9f), radius = size.width * 0.5f, center = Offset(size.width * 0.5f, size.height * 0.5f))
                    }
                }
            }
            else -> {
                Spacer(modifier = Modifier.size(1.dp))
            }
        }
    }
}
