package com.seven.play7.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The accent for Appearance > Dynamic Color: taken from the cover of the track that
 * is playing, so the app follows the music. Nothing is invented when the cover is
 * missing or unreadable, and the caller falls back to the chosen accent swatch.
 */
@Composable
fun rememberArtworkAccent(enabled: Boolean, artwork: Uri?): Color? {
    val context = LocalContext.current
    val key = remember(enabled, artwork) { if (enabled) artwork else null }
    val accent by produceState<Color?>(initialValue = null, key) {
        value = if (key == null) null else withContext(Dispatchers.IO) { accentFrom(context, key) }
    }
    return accent
}

/** The most common strong colour in the cover, darkened enough to carry white text. */
internal fun accentFrom(context: Context, uri: Uri): Color? = runCatching {
    val options = BitmapFactory.Options().apply { inSampleSize = 16 }
    val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, options)
    } ?: return null
    val accent = dominantColour(bitmap)
    bitmap.recycle()
    accent
}.getOrNull()

private fun dominantColour(bitmap: Bitmap): Color? {
    val width = bitmap.width
    val height = bitmap.height
    if (width <= 0 || height <= 0) return null
    // Bucket the pixels coarsely, keeping only colours with enough life to be an
    // accent: near-grey and near-black covers fall back to the chosen swatch.
    val buckets = HashMap<Int, Int>()
    var samples = 0
    val stepX = (width / 32).coerceAtLeast(1)
    val stepY = (height / 32).coerceAtLeast(1)
    var y = 0
    while (y < height) {
        var x = 0
        while (x < width) {
            val pixel = bitmap.getPixel(x, y)
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            val max = maxOf(r, g, b)
            val min = minOf(r, g, b)
            val saturation = if (max == 0) 0f else (max - min).toFloat() / max
            if (max >= 60 && saturation >= 0.25f) {
                val key = (r / 24 shl 16) or (g / 24 shl 8) or (b / 24)
                buckets[key] = (buckets[key] ?: 0) + 1
                samples++
            }
            x += stepX
        }
        y += stepY
    }
    if (samples == 0) return null
    val best = buckets.maxByOrNull { it.value }?.key ?: return null
    var sumR = 0L
    var sumG = 0L
    var sumB = 0L
    var count = 0L
    y = 0
    while (y < height) {
        var x = 0
        while (x < width) {
            val pixel = bitmap.getPixel(x, y)
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            val key = (r / 24 shl 16) or (g / 24 shl 8) or (b / 24)
            if (key == best) {
                sumR += r
                sumG += g
                sumB += b
                count++
            }
            x += stepX
        }
        y += stepY
    }
    if (count == 0L) return null
    return readableAccent(
        Color(
            red = (sumR / count).toInt(),
            green = (sumG / count).toInt(),
            blue = (sumB / count).toInt(),
        )
    )
}

/** Keeps the accent readable: white text needs a colour this deep. */
private fun readableAccent(colour: Color): Color {
    val luminance = 0.2126f * colour.red + 0.7152f * colour.green + 0.0722f * colour.blue
    val factor = if (luminance > 0.55f) 0.55f / luminance else 1f
    return Color(
        red = (colour.red * factor).coerceIn(0f, 1f),
        green = (colour.green * factor).coerceIn(0f, 1f),
        blue = (colour.blue * factor).coerceIn(0f, 1f),
        alpha = 1f,
    )
}

/**
 * The other half of Appearance > Dynamic Color: the accent Android itself derives from the
 * wallpaper, through the platform's dynamic colour, on Android 12 and newer.
 *
 * The instructions file names the switch but never says where the colour comes from. This
 * is what the name means on Android, and it matters here: the artwork half only shows when a
 * track has a cover, and a library with no embedded art would otherwise see the switch do
 * nothing at all. Below Android 12 there is no platform palette, so this returns null and
 * the caller falls back to the chosen swatch, which is the honest outcome on those phones.
 */
@Composable
fun rememberSystemAccent(enabled: Boolean, dark: Boolean): Color? {
    val context = LocalContext.current
    return remember(enabled, dark) {
        if (!enabled || android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S) {
            null
        } else {
            runCatching {
                val scheme = if (dark) {
                    androidx.compose.material3.dynamicDarkColorScheme(context)
                } else {
                    androidx.compose.material3.dynamicLightColorScheme(context)
                }
                scheme.primary
            }.getOrNull()
        }
    }
}
