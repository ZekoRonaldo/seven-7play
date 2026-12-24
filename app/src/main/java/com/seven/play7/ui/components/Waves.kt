package com.seven.play7.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/** Fine-line wave field used on Splash, Now Playing, Equalizer, Audio Effects and Lyrics. */
@Composable
fun WaveField(
    modifier: Modifier = Modifier,
    colors: List<Color>,
    lineCount: Int = 26,
    amplitude: Float = 0.28f,
    phase: Float = 0f,
    strokeWidth: Dp = 0.9.dp,
    height: Dp = 220.dp,
) {
    Box(modifier.fillMaxWidth().height(height)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val brush = Brush.horizontalGradient(colors)
            repeat(lineCount) { i ->
                val t = i / (lineCount - 1f)
                val path = Path()
                val baseY = h * (0.12f + t * 0.82f)
                val amp = h * amplitude * (0.35f + 0.65f * (1f - t))
                var x = 0f
                path.moveTo(0f, baseY)
                while (x <= w) {
                    val p = x / w
                    val y = baseY +
                        sin((p * 2.2f * PI + phase).toDouble()).toFloat() * amp * 0.55f +
                        sin((p * 5.1f * PI + phase * 1.7f + i * 0.12f).toDouble()).toFloat() * amp * 0.25f
                    path.lineTo(x, y)
                    x += 6f
                }
                drawPath(
                    path = path,
                    brush = brush,
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round),
                    alpha = 0.16f + 0.5f * (1f - t),
                )
            }
        }
    }
}

/** Single glowing arc used at the bottom of Now Playing. */
@Composable
fun GlowArc(modifier: Modifier = Modifier, color: Color, height: Dp = 160.dp) {
    Canvas(modifier.fillMaxWidth().height(height)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(0f, h)
            cubicTo(w * 0.25f, h * 0.15f, w * 0.75f, h * 0.15f, w, h)
        }
        drawPath(path, Brush.horizontalGradient(listOf(color.copy(alpha = 0.1f), color, color.copy(alpha = 0.1f))), style = Stroke(width = 2f))
        repeat(8) { i ->
            val p = Path().apply {
                moveTo(0f, h - i * 6f)
                cubicTo(w * 0.25f, h * 0.15f + i * 8f, w * 0.75f, h * 0.15f + i * 8f, w, h - i * 6f)
            }
            drawPath(p, color.copy(alpha = 0.10f - i * 0.01f), style = Stroke(width = 1f))
        }
    }
}

@Composable
fun VerticalWaveBars(modifier: Modifier = Modifier, color: Color, height: Dp = 90.dp, bars: Int = 48) {
    Canvas(modifier.fillMaxWidth().height(height)) {
        val gap = size.width / bars
        repeat(bars) { i ->
            val t = i / bars.toFloat()
            val amp = (sin((t * 6 * PI).toDouble()).toFloat() * 0.5f + 0.5f) * size.height * 0.85f
            drawLine(
                color = color.copy(alpha = 0.35f),
                start = Offset(i * gap + gap / 2, size.height),
                end = Offset(i * gap + gap / 2, size.height - amp),
                strokeWidth = gap * 0.35f,
                cap = StrokeCap.Round,
            )
        }
    }
}
