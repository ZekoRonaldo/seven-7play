package com.seven.play7.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.seven.play7.ui.theme.AuroraTheme

/**
 * Thin track with a glowing round thumb, as in the mockups.
 * [onValueChange] is called continuously while dragging; [onValueChangeFinished] when released.
 */
@Composable
fun AuroraSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    height: Dp = 28.dp,
    trackHeight: Dp = 10.dp,
    thumbRadius: Dp = 13.dp,
    enabled: Boolean = true,
    colors: Pair<Color, Color>? = null,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val c = AuroraTheme.colors
    val start = colors?.first ?: c.accent
    val end = colors?.second ?: c.seekAccentCompat()
    var widthPx by remember { mutableStateOf(1f) }
    val span = (range.endInclusive - range.start).takeIf { it != 0f } ?: 1f
    fun fraction(v: Float) = ((v - range.start) / span).coerceIn(0f, 1f)

    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .pointerInput(range, enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { off ->
                    val f = (off.x / size.width).coerceIn(0f, 1f)
                    onValueChange(range.start + f * span)
                    onValueChangeFinished?.invoke()
                }
            }
            .pointerInput(range, enabled) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragEnd = { onValueChangeFinished?.invoke() },
                ) { change, _ ->
                    change.consume()
                    val f = (change.position.x / size.width).coerceIn(0f, 1f)
                    onValueChange(range.start + f * span)
                }
            },
    ) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            widthPx = size.width
            val cy = size.height / 2f
            val th = trackHeight.toPx()
            val r = thumbRadius.toPx()
            val usable = size.width - r * 2
            val cx = r + usable * fraction(value)
            drawLine(
                color = c.sliderTrack,
                start = Offset(r, cy),
                end = Offset(size.width - r, cy),
                strokeWidth = th,
                cap = StrokeCap.Round,
            )
            if (enabled) {
                // The filled part glows: a wide soft stroke under a solid one.
                drawLine(
                    brush = Brush.horizontalGradient(listOf(start, end)),
                    start = Offset(r, cy),
                    end = Offset(cx, cy),
                    strokeWidth = th * 2.6f,
                    cap = StrokeCap.Round,
                    alpha = 0.22f,
                )
                drawLine(
                    brush = Brush.horizontalGradient(listOf(start, end)),
                    start = Offset(r, cy),
                    end = Offset(cx, cy),
                    strokeWidth = th,
                    cap = StrokeCap.Round,
                )
            }
            // Large white thumb, as in the mockups.
            drawCircle(
                brush = Brush.radialGradient(listOf(start.copy(alpha = 0.6f), Color.Transparent)),
                radius = r * 2.2f,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.6f),
                radius = r,
                center = Offset(cx, cy),
            )
        }
    }
}

@Composable
private fun com.seven.play7.ui.theme.AuroraColors.seekAccentCompat(): Color = com.seven.play7.ui.theme.Tokens.SeekAccent
