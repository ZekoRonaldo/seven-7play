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
import kotlin.math.abs
import kotlin.math.sin

/**
 * The glowing wave: one dense, bright ribbon rather than a set of thin lines, as his mockups
 * draw it on Splash, Home, Now Playing, Equalizer, Audio Effects and Sleep Timer.
 *
 * The ribbon is a filled band whose centre follows two sine waves, a soft bloom behind it, and
 * bright strands packed inside the band with a white-hot core line. [phase] advances with
 * playback, so the ribbon moves while music plays; [amplitude] carries the level.
 */
@Composable
fun WaveField(
    modifier: Modifier = Modifier,
    colors: List<Color>,
    lineCount: Int = 18,
    amplitude: Float = 0.30f,
    phase: Float = 0f,
    strokeWidth: Dp = 0.9.dp,
    height: Dp = 220.dp,
    // Where the core sits in the box, from the top. The mockups put the ribbon low in
    // its own box on Now Playing, so that screen asks for a lower centre.
    centreFraction: Float = 0.56f,
) {
    val grad = if (colors.size < 2) listOf(colors.first(), colors.first()) else colors
    Box(modifier.fillMaxWidth().height(height)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val brush = Brush.horizontalGradient(grad)
            val strands = lineCount.coerceAtLeast(6)

            fun centre(x: Float): Float {
                val p = x / w
                return h * centreFraction +
                    sin((p * 2.1f * PI + phase).toDouble()).toFloat() * h * amplitude * 0.62f +
                    sin((p * 4.6f * PI + phase * 1.6f).toDouble()).toFloat() * h * amplitude * 0.18f
            }

            fun band(x: Float): Float {
                val p = x / w
                return h * (0.055f + 0.045f * (0.5f + 0.5f * sin((p * 2.1f * PI + phase + 0.9f).toDouble()).toFloat()))
            }

            // Soft bloom behind the ribbon, so the band glows rather than sits on the page.
            // Seven thin layers with small steps instead of four wide ones: four wide
            // strokes read as separate bands stacked up the screen, a stack of thin ones
            // reads as one soft glow.
            repeat(7) { i ->
                val spread = band(0f) * (1.15f + 0.45f * i)
                val path = Path()
                var x = 0f
                path.moveTo(0f, centre(0f) - spread)
                while (x <= w) {
                    path.lineTo(x, centre(x) - spread)
                    x += 10f
                }
                drawPath(
                    path = path,
                    brush = brush,
                    style = Stroke(width = (band(0f) * (1.0f + 0.45f * i)), cap = StrokeCap.Round),
                    alpha = 0.085f - 0.009f * i,
                )
            }

            // The ribbon body.
            val steps = 72
            val top = ArrayList<Offset>(steps + 1)
            val bottom = ArrayList<Offset>(steps + 1)
            for (i in 0..steps) {
                val x = w * i / steps
                val b = band(x)
                top.add(Offset(x, centre(x) - b))
                bottom.add(Offset(x, centre(x) + b))
            }
            val body = Path()
            body.moveTo(top.first().x, top.first().y)
            for (i in 1 until top.size) body.lineTo(top[i].x, top[i].y)
            for (i in bottom.indices.reversed()) body.lineTo(bottom[i].x, bottom[i].y)
            body.close()
            drawPath(body, brush, alpha = 0.58f)

            // Bright strands packed inside the band.
            repeat(strands) { i ->
                val t = i / (strands - 1f)
                val off = (t - 0.5f) * 2f
                val path = Path()
                var x = 0f
                path.moveTo(0f, centre(0f) + off * band(0f) * 0.92f)
                while (x <= w) {
                    path.lineTo(x, centre(x) + off * band(x) * 0.92f)
                    x += 6f
                }
                drawPath(
                    path = path,
                    brush = brush,
                    style = Stroke(width = 1.3f, cap = StrokeCap.Round),
                    alpha = 0.15f + 0.50f * (1f - abs(off)),
                )
            }

            // White-hot core line, brightest in the middle of the screen.
            val core = Path()
            var x = 0f
            core.moveTo(0f, centre(0f))
            while (x <= w) {
                core.lineTo(x, centre(x))
                x += 6f
            }
            val coreBrush = Brush.horizontalGradient(
                grad.map { it.copy(alpha = 0.25f) }.let { faded ->
                    val mid = grad.size / 2
                    faded.toMutableList().also { it[mid] = Color.White }
                }
            )
            // A wide soft pass along the core first, so the white line sits inside its
            // own glow rather than on a flat band.
            drawPath(
                core,
                Brush.horizontalGradient(grad.map { it.copy(alpha = 0.30f) }),
                style = Stroke(width = band(0f) * 1.1f, cap = StrokeCap.Round),
            )
            drawPath(core, coreBrush, style = Stroke(width = 3.2f, cap = StrokeCap.Round))
        }
    }
}

/** Single glowing arc, kept for the shapes that still call it. */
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
