package com.seven.play7.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.seven.play7.ui.theme.AuroraTheme

/**
 * The seek bar, drawn as the track's own shape.
 *
 * [waveform] is the real amplitude of the file, one value per bucket, from the decoder. The
 * played part is tinted with the accent gradient and the rest is dimmed white, so how far
 * through the song he is can be read at a glance. The thumb is the same bright circle as
 * everywhere else and drags exactly as before, and tapping jumps.
 *
 * When there is no waveform yet, or the file could not be decoded, it draws the flat line the
 * bar has today. It never waits for the decoder and never blocks playback: the waveform simply
 * appears when it is ready.
 *
 * Right to left: the whole bar is mirrored, so in Arabic the song runs right to left like the
 * text does. Narrow widths: the number of bars drops with the width instead of the bars
 * collapsing into a smear.
 */
@Composable
fun WaveformSeekBar(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    waveform: FloatArray? = null,
    height: Dp = 34.dp,
    thumbRadius: Dp = 13.dp,
    enabled: Boolean = true,
    colors: Pair<Color, Color>? = null,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val c = AuroraTheme.colors
    val start = colors?.first ?: c.accent
    val end = colors?.second ?: com.seven.play7.ui.theme.Tokens.SeekAccent
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val span = (range.endInclusive - range.start).takeIf { it != 0f } ?: 1f

    fun fraction(v: Float) = ((v - range.start) / span).coerceIn(0f, 1f)
    // Where a touch lands on the bar, in song order. In right to left the start of the song is
    // at the right edge, so the fraction is measured from there.
    fun fractionAt(x: Float, width: Float): Float {
        val raw = (x / width).coerceIn(0f, 1f)
        return if (rtl) 1f - raw else raw
    }

    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .pointerInput(range, enabled, rtl) {
                if (!enabled) return@pointerInput
                detectTapGestures { off ->
                    onValueChange(range.start + fractionAt(off.x, size.width.toFloat()) * span)
                    onValueChangeFinished?.invoke()
                }
            }
            .pointerInput(range, enabled, rtl) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragEnd = { onValueChangeFinished?.invoke() },
                ) { change, _ ->
                    change.consume()
                    onValueChange(range.start + fractionAt(change.position.x, size.width.toFloat()) * span)
                }
            },
    ) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val w = size.width
            val cy = size.height / 2f
            val r = thumbRadius.toPx()
            val usable = (w - r * 2f).coerceAtLeast(1f)
            val played = fraction(value)
            // Distance from the left edge to the thumb, in pixels, following the text direction.
            val thumbX = if (rtl) w - r - usable * played else r + usable * played
            val grad = Brush.horizontalGradient(
                listOf(start, end),
                startX = if (rtl) w - r else r,
                endX = if (rtl) r else w - r,
            )

            if (waveform == null || waveform.isEmpty()) {
                // The flat bar, exactly as it looks before a waveform exists.
                drawLine(
                    color = c.sliderTrack,
                    start = Offset(r, cy),
                    end = Offset(w - r, cy),
                    strokeWidth = 10.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                if (enabled) {
                    drawLine(
                        brush = grad,
                        start = Offset(if (rtl) w - r else r, cy),
                        end = Offset(thumbX, cy),
                        strokeWidth = 26.dp.toPx(),
                        cap = StrokeCap.Round,
                        alpha = 0.22f,
                    )
                    drawLine(
                        brush = grad,
                        start = Offset(if (rtl) w - r else r, cy),
                        end = Offset(thumbX, cy),
                        strokeWidth = 10.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            } else {
                // Bars from the track's own shape. One bucket is never narrower than a couple of
                // pixels, so a narrow screen shows fewer bars rather than an unreadable block.
                val minPitch = 3.4.dp.toPx()
                val count = (usable / minPitch).toInt().coerceIn(8, waveform.size)
                val pitch = usable / count
                val barWidth = (pitch * 0.58f).coerceAtLeast(1.2f)
                val maxHalf = size.height * 0.42f
                for (i in 0 until count) {
                    val level = waveform[(i.toFloat() / count * waveform.size).toInt().coerceIn(0, waveform.size - 1)]
                    val half = (maxHalf * (0.14f + 0.86f * level.coerceIn(0f, 1f))).coerceAtLeast(0.8f)
                    val along = (i + 0.5f) / count
                    val x = if (rtl) w - r - usable * along else r + usable * along
                    val isPlayed = along <= played
                    drawLine(
                        brush = if (isPlayed) grad else Brush.horizontalGradient(
                            listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.24f))
                        ),
                        start = Offset(x, cy - half),
                        end = Offset(x, cy + half),
                        strokeWidth = barWidth,
                        cap = StrokeCap.Round,
                    )
                }
            }

            // The thumb, with its glow, exactly where the flat bar put it.
            drawCircle(
                brush = Brush.radialGradient(listOf(start.copy(alpha = 0.6f), Color.Transparent)),
                radius = r * 2.2f,
                center = Offset(thumbX, cy),
            )
            drawCircle(
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.6f),
                radius = r,
                center = Offset(thumbX, cy),
            )
        }
    }
}
