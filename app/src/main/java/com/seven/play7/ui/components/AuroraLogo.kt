package com.seven.play7.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The SEVEN 7PLAY mark: a rounded, glossy play triangle in blue, violet, pink and orange. */
@Composable
fun AuroraLogo(size: Dp = 120.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        val w = s
        val h = s
        val body = Path().apply {
            moveTo(w * 0.30f, h * 0.08f)
            cubicTo(w * 0.62f, h * 0.02f, w * 0.95f, h * 0.24f, w * 0.92f, h * 0.52f)
            cubicTo(w * 0.89f, h * 0.80f, w * 0.60f, h * 0.97f, w * 0.36f, h * 0.88f)
            cubicTo(w * 0.12f, h * 0.79f, w * 0.02f, h * 0.52f, w * 0.12f, h * 0.32f)
            cubicTo(w * 0.18f, h * 0.18f, w * 0.22f, h * 0.11f, w * 0.30f, h * 0.08f)
            close()
        }
        drawPath(
            body,
            Brush.linearGradient(
                listOf(Color(0xFF2F6BFF), Color(0xFF6B4BFF), Color(0xFFB06BFF)),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            ),
        )
        val pink = Path().apply {
            moveTo(w * 0.12f, h * 0.55f)
            cubicTo(w * 0.30f, h * 0.45f, w * 0.48f, h * 0.62f, w * 0.46f, h * 0.86f)
            cubicTo(w * 0.30f, h * 0.94f, w * 0.14f, h * 0.80f, w * 0.12f, h * 0.55f)
            close()
        }
        drawPath(pink, Brush.linearGradient(listOf(Color(0xFFFF4D6D), Color(0xFFFFA24D)), start = Offset(0f, h * 0.5f), end = Offset(w * 0.5f, h)))
        val play = Path().apply {
            moveTo(w * 0.44f, h * 0.33f)
            lineTo(w * 0.44f, h * 0.67f)
            lineTo(w * 0.72f, h * 0.50f)
            close()
        }
        drawPath(play, Color.White)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(w * 0.34f, h * 0.24f),
                radius = s * 0.22f,
            ),
            radius = s * 0.22f,
            center = Offset(w * 0.34f, h * 0.24f),
        )
    }
}
