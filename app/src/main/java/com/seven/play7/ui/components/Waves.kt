package com.seven.play7.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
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
 * His crop is one surface in perspective. A height field makes a tall hump in the middle
 * with a lower hump either side of it, and every mesh line is displaced by that same field,
 * so the rows climb the humps and the far rows compress over them instead of a flat grid
 * with an arc floating above it. Everything is drawn wider than the box, so the mesh runs
 * off both screen edges instead of ending in a visible cut.
 *
 * [phase] moves the ripple and the star twinkle; [amplitude] (0 to 1) sets how high the
 * surface rises. Both come from playback, so the landscape moves with the music.
 */
/**
 * The shapes the visualiser can take. [AURORA] is the landscape the mockups draw and stays
 * the default; the others are the same surface reacting in a different shape, so switching
 * style never changes what the screen is, only how the music is drawn.
 */
enum class WaveStyle(@androidx.annotation.StringRes val labelRes: Int) {
    AURORA(com.seven.play7.R.string.wave_style_aurora),
    PEAKS(com.seven.play7.R.string.wave_style_peaks),
    BARS(com.seven.play7.R.string.wave_style_bars),
    ;

    companion object {
        fun of(index: Int): WaveStyle = entries.getOrElse(index) { AURORA }
    }
}

@Composable
fun WaveLandscape(
    modifier: Modifier = Modifier,
    colors: List<Color>,
    height: Dp = 300.dp,
    phase: Float = 0f,
    amplitude: Float = 0.7f,
    stars: Boolean = true,
    // Live band levels from the audio pipeline, 0 to 1. Null means no audio to follow, and
    // the surface falls back to its own slow motion so the screen is never dead.
    levels: FloatArray? = null,
    style: WaveStyle = WaveStyle.AURORA,
    // When the box does not reach the bottom of the screen, the mesh would end in a hard
    // horizontal cut. Passing the colour behind it fades the last stretch of mesh into
    // that colour instead, so it dissolves rather than stopping.
    fadeBottom: Color? = null,
    // How hard the last beat is still ringing, 1 down to 0, straight from the audio tap. It
    // kicks the surface on a hit rather than only letting the level lift it.
    beat: Float = 0f,
    // The surface on glass: a faint compressed mirror of it hangs below the front edge. It
    // needs its own room under the box, so the mesh itself is drawn exactly where it was.
    reflection: Boolean = false,
    reflectionHeight: Dp = 0.dp,
) {
    val grad = if (colors.size < 2) listOf(colors.first(), colors.first()) else colors
    val mid = grad[grad.size / 2]
    Box(modifier.fillMaxWidth().height(height + if (reflection) reflectionHeight else 0.dp)) {
        // Clipped to its own box: on a hard beat the surface climbs, and it must climb inside
        // the visualiser rather than over the lyric line and the controls above it.
        Canvas(Modifier.fillMaxSize().clipToBounds()) {
            val w = size.width
            // The mesh keeps its own height and position; a reflection gets the extra space
            // underneath, so switching it on changes nothing about the surface itself.
            val h = height.toPx()
            val reflH = if (reflection) reflectionHeight.toPx() else 0f
            val kick = 1f + 0.55f * beat.coerceIn(0f, 1f)
            val brush = Brush.horizontalGradient(grad)
            val horizon = h * 0.58f
            val rise = h * 0.40f * (0.60f + 0.40f * amplitude.coerceIn(0f, 1f)) *
                (1f + 0.32f * beat.coerceIn(0f, 1f))
            val depthSpan = h - horizon

            // One height field drives the whole drawing: the tall centre hump, a lower
            // hump at roughly a third and two thirds across, and the ripple that moves
            // with the music.
            // The level at a point across the surface: a band for live audio, or the slow
            // ripple when there is nothing to follow.
            val live = levels != null && levels.any { it > 0.015f }
            fun levelAt(u: Float): Float {
                val lv = levels
                if (live && lv != null) {
                    // Interpolate between neighbouring bands: five bands read as five steps
                    // across the width, and a stepped surface looks like a fault, not music.
                    val t = ((u + 1.35f) / 2.70f).coerceIn(0f, 1f) * (lv.size - 1)
                    val i = t.toInt().coerceIn(0, lv.size - 1)
                    val j = (i + 1).coerceAtMost(lv.size - 1)
                    val f = t - i
                    val smooth = f * f * (3f - 2f * f)
                    return lv[i] * (1f - smooth) + lv[j] * smooth
                }
                // Nothing to follow: the slow ripple the design already draws. It is not a
                // level, so the surface keeps the height the mockups give it.
                return 0.5f + 0.5f * sin(phase + u * 5.2f)
            }

            fun hump(u: Float): Float {
                fun g(at: Float, spread: Float): Float {
                    val t = (u - at) / spread
                    return kotlin.math.exp(-(t * t).toDouble()).toFloat()
                }
                val ripple = 0.88f + 0.12f * sin(phase + u * 5.2f)
                val shape = 0.40f + 0.60f * g(0f, 0.55f) + 0.28f * g(0.90f, 0.42f) + 0.28f * g(-0.90f, 0.42f)
                // At rest the surface keeps exactly the height the design gives it (1.0).
                // Live, the bands move it: quiet music sits lower than the design, loud music
                // climbs past it, so the drawing follows what is playing rather than time.
                val drive = if (!live) 1.0f else when (style) {
                    WaveStyle.AURORA -> 0.45f + 1.50f * levelAt(u)
                    // Peaks: the same surface, driven harder, so the bands stand up.
                    WaveStyle.PEAKS -> 0.10f + 2.60f * levelAt(u) * levelAt(u)
                    WaveStyle.BARS -> 0.15f + 1.90f * levelAt(u)
                }
                return shape * ripple * drive * kick
            }

            // Perspective: far rows shrink towards the centre and squeeze towards the
            // horizon; the surface flattens as it comes towards the viewer.
            fun screenX(u: Float, d: Float): Float = w / 2f + u * w * 0.52f * (0.38f + 0.62f * d)
            fun floorY(d: Float): Float =
                horizon + depthSpan * d.toDouble().pow(1.6).toFloat()
            fun surfaceY(u: Float, d: Float): Float =
                (floorY(d) - hump(u) * rise * (1f - d).toDouble().pow(1.4).toFloat())
                    // A hard beat lifts the surface; it stops just under the top of its own box
                    // instead of climbing over the lyric line, so the peak flattens rather than
                    // being cut off.
                    .coerceAtLeast(h * 0.035f)

            val peakY = surfaceY(0f, 0.04f)
            // The bloom is tinted, not white, and wide enough that its fade finishes off
            // the box: a white wash with a short radius showed its own circular edge.
            val bloomCentre = Offset(w / 2f, peakY + h * 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        mid.copy(alpha = 0.48f),
                        grad.first().copy(alpha = 0.22f),
                        Color.Transparent,
                    ),
                    center = bloomCentre,
                    radius = w * 0.78f,
                ),
                radius = w * 0.78f,
                center = bloomCentre,
            )
            // A tighter, hotter halo right at the peak, so the surface looks lit from
            // inside rather than drawn on.
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = 0.30f),
                        mid.copy(alpha = 0.18f),
                        Color.Transparent,
                    ),
                    center = Offset(w / 2f, peakY),
                    radius = w * 0.30f,
                ),
                radius = w * 0.30f,
                center = Offset(w / 2f, peakY),
            )

            if (style == WaveStyle.BARS) {
                // Bars: the same floor and the same light, but each band is a standing bar
                // rather than a hump, so the three styles are genuinely three pictures.
                val bars = 26
                for (i in 0..bars) {
                    val u = -1.30f + 2.60f * (i / bars.toFloat())
                    // At rest the bars still stand: a preview strip of near-flat bars reads as
                    // an empty box, not as a style.
                    val level = if (live) levelAt(u) else 0.45f + 0.15f * sin(phase + u * 4.0f)
                    val baseY = floorY(1f)
                    val topY = baseY - (h * 0.62f) * level * (1f + 0.45f * beat.coerceIn(0f, 1f)) - h * 0.04f
                    val bx = screenX(u, 1f)
                    val width = (w / bars) * 0.42f
                    drawLine(
                        brush = brush,
                        start = Offset(bx, baseY),
                        end = Offset(bx, topY),
                        strokeWidth = width,
                        alpha = 0.55f,
                    )
                    drawLine(
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.0f)),
                            startY = topY,
                            endY = topY + h * 0.10f,
                        ),
                        start = Offset(bx, topY),
                        end = Offset(bx, topY + h * 0.10f),
                        strokeWidth = width,
                        alpha = 0.9f,
                    )
                }
            } else {
            // Rows across the surface: displaced by the humps, compressed by perspective.
            val rows = 54
            for (i in 0..rows) {
                val d = 0.04f + 0.96f * (i / rows.toFloat())
                val path = Path()
                var u = -1.35f
                path.moveTo(screenX(u, d), surfaceY(u, d))
                while (u <= 1.35f) {
                    u += 0.03f
                    path.lineTo(screenX(u, d), surfaceY(u, d))
                }
                drawPath(path, brush, style = Stroke(width = 0.8f), alpha = 0.24f + 0.52f * d)
            }

            // Columns down the surface: the fan that runs off both edges.
            val cols = 96
            for (i in 0..cols) {
                val u = -1.35f + 2.70f * (i / cols.toFloat())
                val path = Path()
                var d = 0.04f
                path.moveTo(screenX(u, d), surfaceY(u, d))
                while (d <= 1f) {
                    d += 0.04f
                    path.lineTo(screenX(u, d), surfaceY(u, d))
                }
                val edge = abs(u) / 1.35f
                drawPath(
                    path,
                    brush,
                    style = Stroke(width = 0.8f),
                    alpha = (0.55f * (1f - edge * 0.45f)).coerceAtLeast(0.12f),
                )
            }

            // Short rays fanning up off the surface, the fine filaments in his crop.
            val rayCount = 60
            for (i in 0..rayCount) {
                val ru = -1.35f + 2.70f * (i / rayCount.toFloat())
                val baseY = surfaceY(ru, 0.04f)
                val len = h * (0.08f + 0.16f * hump(ru))
                drawLine(
                    brush = brush,
                    start = Offset(screenX(ru, 0.04f), baseY),
                    end = Offset(screenX(ru, 0.04f) + (ru) * w * 0.06f, baseY - len),
                    strokeWidth = 1.0f,
                    alpha = (0.24f * (1f - abs(ru) / 1.6f)).coerceAtLeast(0.04f),
                )
            }

            // The hot core along the top of the surface: a wide glow pass, a tinted line,
            // then the near-white line itself.
            val core = Path()
            var u = -1.35f
            core.moveTo(screenX(u, 0.04f), surfaceY(u, 0.04f))
            while (u <= 1.35f) {
                u += 0.02f
                core.lineTo(screenX(u, 0.04f), surfaceY(u, 0.04f))
            }
            // No fill anywhere: his surface is dark between the lines and every bit of its
            // light comes from the strokes. A translucent fill is what made it milky.
            drawPath(
                core,
                brush,
                style = Stroke(width = h * 0.045f, cap = StrokeCap.Round),
                alpha = (0.34f + 0.22f * beat.coerceIn(0f, 1f)).coerceAtMost(0.7f),
            )
            drawPath(
                core,
                Brush.horizontalGradient(grad.map { it.copy(alpha = 1f) }),
                style = Stroke(width = 2.6f, cap = StrokeCap.Round),
            )
            drawPath(
                core,
                Brush.horizontalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.80f),
                        Color.White,
                        Color.White.copy(alpha = 0.80f),
                    )
                ),
                style = Stroke(width = 1.4f + 0.7f * beat.coerceIn(0f, 1f), cap = StrokeCap.Round),
            )

            }

            if (fadeBottom != null) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(fadeBottom.copy(alpha = 0f), fadeBottom),
                        startY = h * 0.70f,
                        endY = h,
                    ),
                    topLeft = Offset(0f, h * 0.70f),
                    size = Size(w, h * 0.30f),
                )
            }

            // The reflection: the same surface, mirrored about its front edge, compressed and
            // faint, so it reads as sitting on glass. Only the nearest stretch of it is
            // mirrored and each row fades with its depth, which is what keeps it a reflection
            // rather than a second drawing.
            if (reflection && reflH > 0f) {
                fun mirrorY(y: Float): Float = h + (h - y) * 0.50f
                clipRect(top = h, bottom = h + reflH) {
                    if (style == WaveStyle.BARS) {
                        val bars = 26
                        for (i in 0..bars) {
                            val u = -1.30f + 2.60f * (i / bars.toFloat())
                            val level = if (live) levelAt(u) else 0.45f + 0.15f * sin(phase + u * 4.0f)
                            val baseY = floorY(1f)
                            val topY = baseY - (h * 0.62f) * level * (1f + 0.45f * beat.coerceIn(0f, 1f)) - h * 0.04f
                            val depth = (mirrorY(topY) - h).coerceAtLeast(0f)
                            if (depth <= 0.5f) continue
                            val bx = screenX(u, 1f)
                            val width = (w / bars) * 0.42f
                            drawLine(
                                brush = brush,
                                start = Offset(bx, h),
                                end = Offset(bx, h + depth),
                                strokeWidth = width,
                                alpha = (0.22f * (1f - depth / reflH)).coerceIn(0f, 0.24f),
                            )
                        }
                    } else {
                        val rowsToMirror = 14
                        for (j in 0 until rowsToMirror) {
                            val d = 1f - j * 0.045f
                            val path = Path()
                            var u = -1.35f
                            path.moveTo(screenX(u, d), mirrorY(surfaceY(u, d)))
                            while (u <= 1.35f) {
                                u += 0.03f
                                path.lineTo(screenX(u, d), mirrorY(surfaceY(u, d)))
                            }
                            val depth = (mirrorY(surfaceY(0f, d)) - h).coerceAtLeast(0f)
                            val alpha = (0.30f * (1f - depth / reflH)).coerceIn(0f, 0.30f)
                            drawPath(path, brush, style = Stroke(width = 0.9f), alpha = alpha)
                        }
                        // The lit front edge, mirrored, so the glass carries the same light.
                        val mirroredEdge = Path()
                        var u = -1.35f
                        mirroredEdge.moveTo(screenX(u, 1f), mirrorY(surfaceY(u, 1f)))
                        while (u <= 1.35f) {
                            u += 0.02f
                            mirroredEdge.lineTo(screenX(u, 1f), mirrorY(surfaceY(u, 1f)))
                        }
                        drawPath(
                            mirroredEdge,
                            brush,
                            style = Stroke(width = 1.8f, cap = StrokeCap.Round),
                            alpha = 0.22f,
                        )
                    }
                }
            }

            // Faint stars above the surface. Fixed seed: they twinkle, they do not jump.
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
