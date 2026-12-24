package com.seven.play7.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * What an icon belongs to. Every icon in the app is painted by its area, never
 * by its own hand-picked colour, so a new icon never needs a new decision.
 */
enum class IconArea { PLAYBACK, LIBRARY, AUDIO, APP }

/** One icon's paint: the glyph colour and the tint of the tile behind it. */
data class IconPaint(val tint: Color, val tile: Color)

/**
 * How icon colour is decided. Three rules, one per look, chosen on the phone:
 *
 * AREA  - the area's own hue: playback violet, library blue, audio tools teal, app settings indigo.
 * RAMP  - one aurora ramp from violet through blue to teal, walking down each list in order.
 * QUIET - neutral everywhere; only the primary row of a card and the active tab carry colour.
 */
enum class IconStyle { AREA, RAMP, QUIET }

val LocalIconStyle = staticCompositionLocalOf { IconStyle.AREA }

private val Violet = Tokens.Primary      // #5838FD
private val Blue = Tokens.AccentBlue     // #267FFE
private val Teal = Color(0xFF12B5A5)
private val Indigo = Color(0xFF5C6BC0)

fun areaHue(area: IconArea): Color = when (area) {
    IconArea.PLAYBACK -> Violet
    IconArea.LIBRARY -> Blue
    IconArea.AUDIO -> Teal
    IconArea.APP -> Indigo
}

/** Violet to blue to teal, the same order the background glow runs. */
private fun rampHue(fraction: Float): Color {
    val f = fraction.coerceIn(0f, 1f)
    return if (f <= 0.5f) lerp(Violet, Blue, f / 0.5f) else lerp(Blue, Teal, (f - 0.5f) / 0.5f)
}

/**
 * The one place an icon gets its colour. [index] and [total] place the icon in
 * its list so the ramp can walk; [primary] marks the row a card leads with.
 */
@Composable
fun iconPaint(
    area: IconArea,
    index: Int = 0,
    total: Int = 1,
    primary: Boolean = false,
): IconPaint {
    val c = AuroraTheme.colors
    return when (LocalIconStyle.current) {
        IconStyle.AREA -> {
            val hue = areaHue(area)
            IconPaint(hue, hue.copy(alpha = 0.16f))
        }
        IconStyle.RAMP -> {
            val fraction = if (total <= 1) 0f else index.toFloat() / (total - 1).toFloat()
            val hue = rampHue(fraction)
            IconPaint(hue, hue.copy(alpha = 0.16f))
        }
        IconStyle.QUIET -> {
            val hue = areaHue(area)
            IconPaint(
                tint = if (primary) hue else c.textSecondary,
                tile = if (primary) hue.copy(alpha = 0.16f) else c.textPrimary.copy(alpha = 0.06f),
            )
        }
    }
}
