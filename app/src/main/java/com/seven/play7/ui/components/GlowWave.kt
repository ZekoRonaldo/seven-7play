package com.seven.play7.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.sin

/**
 * The glowing wave the mockup puts behind the player: fine blue and pink lines that
 * move while a track plays and settle when it is paused.
 *
 * The motion follows playback: it runs only while the player is playing, and its
 * height follows the position through the track so it breathes with the song rather
 * than looping on its own clock. Reading the real spectrum would need the
 * RECORD_AUDIO permission, which this app does not ask for.
 */
@Composable
fun GlowWave(
    playing: Boolean,
    positionMs: Long,
    modifier: Modifier = Modifier,
    lineCount: Int = 9,
    blue: Color = Color(0xFF7FB2FF),
    pink: Color = Color(0xFFFFB0D0),
    alpha: Float = 0.55f,
) {
    val transition = rememberInfiniteTransition(label = "glowwave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )
    // Where the listener is in the track, in seconds, folded into a slow swell.
    val seconds = (positionMs / 1000L).toInt()
    val swell = if (playing) (sin(seconds * 0.35f) * 0.5f + 0.5f) else 0.12f

    Canvas(modifier) {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@Canvas
        val moving = if (playing) phase else 0f
        for (index in 0 until lineCount) {
            val t = if (lineCount == 1) 0f else index.toFloat() / (lineCount - 1)
            val colour = if (index % 2 == 0) blue else pink
            val amplitude = height * (0.05f + 0.16f * swell) * (0.45f + 0.55f * t)
            val yBase = height * (0.25f + 0.55f * t)
            val path = Path()
            var x = 0f
            val step = width / 48f
            while (x <= width) {
                val angle = (x / width) * (2.4f * PI).toFloat() + moving + t * 1.7f
                val y = yBase + sin(angle) * amplitude
                if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                x += step
            }
            translate {
                drawPath(
                    path = path,
                    color = colour.copy(alpha = alpha * (0.35f + 0.65f * t)),
                    style = Stroke(width = if (index == lineCount - 1) 2.4f else 1.6f),
                )
            }
        }
        // A soft glow where the waves cross the middle.
        drawCircle(
            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                colors = listOf(blue.copy(alpha = 0.18f * swell), Color.Transparent),
                center = Offset(width / 2f, height * 0.6f),
                radius = width * 0.6f,
            ),
            radius = width * 0.6f,
            center = Offset(width / 2f, height * 0.6f),
        )
    }
}
