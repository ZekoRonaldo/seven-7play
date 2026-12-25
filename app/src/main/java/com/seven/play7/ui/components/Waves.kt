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

/**
 * The mockup's Now Playing visualiser: a lit wireframe landscape, not a stroked band.
 *
 * His crop shows a floor plane receding to a horizon with a grid converging on the centre,
 * a bright dome rising out of that plane at the middle, thin rays fanning off it, faint
 * stars above, and a white core line where the dome meets the horizon. Everything is drawn
 * wider than the box so the mesh runs off both screen edges instead of ending in a visible
 * cut, and every line is tinted from the same left-to-right gradient the app uses.
 *
 * [phase] moves the dome's ripple and the star twinkle; [amplitude] (0 to 1) sets how high
 * the dome rises. Both come from playback, so the landscape moves with the music.
 */
@Composable
fun WaveLandscape(
    modifier: Modifier = Modifier,
    colors: List<Color>,
    height: Dp = 300.dp,
    phase: Float = 0f,
    amplitude: Float = 0.7f,
    stars: Boolean = true,
) {
    val grad = if (colors.size < 2) listOf(colors.first(), colors.first()) else colors
    val mid = grad[grad.size / 2]
    Box(modifier.fillMaxWidth().height(height)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val brush = Brush.horizontalGradient(grad)
            val horizon = h * 0.58f
            val lift = h * 0.34f * (0.55f + 0.45f * amplitude.coerceIn(0f, 1f))
            val peakY = horizon - lift

            // The dome's top edge: a gaussian hump at the centre with a slow ripple, so it
            // breathes instead of sitting still.
            fun domeY(x: Float): Float {
                val u = (x - w / 2f) / (w * 0.40f)
                val g = kotlin.math.exp(-(u * u).toDouble()).toFloat()
                val ripple = 1f + 0.07f * sin(phase + x / w * 7f)
                return horizon - lift * g * ripple
            }

            // Bloom behind the dome, the light the whole landscape sits in.
            val bloomCentre = Offset(w / 2f, peakY + lift * 0.35f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = 0.55f),
                        mid.copy(alpha = 0.28f),
                        Color.Transparent,
                    ),
                    center = bloomCentre,
                    radius = w * 0.62f,
                ),
                radius = w * 0.62f,
                center = bloomCentre,
            )

            // The floor: lines converging on the vanishing point under the dome, then
            // cross lines that bunch up towards the horizon.
            val vanish = Offset(w / 2f, horizon)
            val columns = 15
            for (k in -columns..columns) {
                val xNear = w / 2f + k * (w / (columns * 0.72f))
                drawLine(
                    brush = brush,
                    start = vanish,
                    end = Offset(xNear, h + h * 0.12f),
                    strokeWidth = 1.1f,
                    alpha = 0.10f,
                )
            }
            val rows = 9
            for (i in 1..rows) {
                val t = (i.toFloat() / rows)
                val y = horizon + (h - horizon) * (t * t)
                drawLine(
                    brush = brush,
                    start = Offset(-w * 0.1f, y),
                    end = Offset(w * 1.1f, y),
                    strokeWidth = 1.0f,
                    alpha = 0.06f + 0.12f * (1f - t),
                )
            }

            // Rays fanning off the dome, wide enough to leave the frame at both ends.
            val rays = 46
            for (i in 0..rays) {
                val t = i / rays.toFloat()
                val x = -w * 0.25f + t * w * 1.5f
                val edge = abs(x - w / 2f) / (w * 0.75f)
                drawLine(
                    brush = brush,
                    start = Offset(w / 2f, peakY),
                    end = Offset(x, h + h * 0.10f),
                    strokeWidth = 1.0f,
                    alpha = (0.16f * (1f - edge * 0.75f)).coerceAtLeast(0.03f),
                )
            }

            // The dome itself, filled and rimmed: the bright thing the eye lands on.
            val dome = Path()
            dome.moveTo(0f, horizon)
            var x = 0f
            while (x <= w) {
                dome.lineTo(x, domeY(x))
                x += 4f
            }
            dome.lineTo(w, horizon)
            dome.close()
            drawPath(dome, brush, alpha = 0.12f)

            // The dome is a lit surface, not an outline: a wash from the rim down to the
            // horizon, with filaments running through it towards the centre.
            drawPath(
                dome,
                Brush.verticalGradient(
                    colors = listOf(mid.copy(alpha = 0.42f), mid.copy(alpha = 0.10f), Color.Transparent),
                    startY = peakY,
                    endY = horizon,
                ),
            )
            val filaments = 90
            for (i in 0..filaments) {
                val fx = w * i / filaments
                val edge = abs(fx - w / 2f) / (w * 0.5f)
                drawLine(
                    brush = brush,
                    start = Offset(fx, domeY(fx)),
                    end = Offset(w / 2f + (fx - w / 2f) * 0.18f, horizon),
                    strokeWidth = 1.0f,
                    alpha = (0.26f * (1f - edge * 0.8f)).coerceAtLeast(0.05f),
                )
            }
            // Rays fanning up off the rim, the way his crop draws them.
            for (i in 0..22) {
                val t = i / 22f
                val ang = Math.PI * (0.15 + 0.70 * t)
                val ex = w / 2f + kotlin.math.cos(ang).toFloat() * w * 0.52f
                val ey = peakY - kotlin.math.sin(ang).toFloat() * h * 0.30f
                drawLine(
                    brush = brush,
                    start = Offset(w / 2f, peakY),
                    end = Offset(ex, ey),
                    strokeWidth = 1.0f,
                    alpha = 0.10f,
                )
            }

            // Glow under the rim, then the rim, then the white core along the horizon.
            val rim = Path()
            rim.moveTo(0f, domeY(0f))
            x = 0f
            while (x <= w) {
                rim.lineTo(x, domeY(x))
                x += 4f
            }
            drawPath(rim, brush, style = Stroke(width = h * 0.05f, cap = StrokeCap.Round), alpha = 0.20f)
            drawPath(rim, brush, style = Stroke(width = 2.0f, cap = StrokeCap.Round), alpha = 0.85f)
            drawPath(
                rim,
                Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.35f), Color.White, Color.White.copy(alpha = 0.35f))),
                style = Stroke(width = 1.6f, cap = StrokeCap.Round),
            )
            drawLine(
                brush = Brush.horizontalGradient(grad.map { it.copy(alpha = 0.55f) }),
                start = Offset(-w * 0.1f, horizon),
                end = Offset(w * 1.1f, horizon),
                strokeWidth = 1.4f,
            )

            // Faint stars above the horizon. Fixed seed: they twinkle, they do not jump.
            if (stars) {
                var seed = 20261225L
                repeat(48) { i ->
                    seed = (seed * 6364136223846793005L + 1442695040888963407L)
                    val rx = ((seed ushr 16) and 0xFFFFL).toFloat() / 0xFFFFL.toFloat()
                    seed = (seed * 6364136223846793005L + 1442695040888963407L)
                    val ry = ((seed ushr 16) and 0xFFFFL).toFloat() / 0xFFFFL.toFloat()
                    val px = -w * 0.05f + rx * w * 1.1f
                    val py = ry * (peakY * 0.92f)
                    val twinkle = 0.35f + 0.35f * sin(phase * 1.3f + i * 0.7f)
                    drawCircle(
                        color = Color.White,
                        radius = 0.9f + 0.7f * rx,
                        center = Offset(px, py),
                        alpha = (twinkle * 0.55f).coerceIn(0f, 0.7f),
                    )
                }
            }
        }
    }
}
