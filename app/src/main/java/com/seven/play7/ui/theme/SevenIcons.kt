package com.seven.play7.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The app's colourised icon set.
 *
 * Every icon is its own illustration: its own two-colour gradient, its own
 * silhouette, its own white glyph. What holds the set together is not a shared
 * hue but one shared overlay, applied identically to every icon in [SevenIconTile]:
 * the same rounded tile, the same corner radius ratio, the same soft wash of
 * light across the top, the same hairline highlight, the same white glyph.
 */
data class SevenIcon(
    /** The name shown on the icon board and used in content descriptions. */
    val name: String,
    val glyph: ImageVector,
    /** Top-left of the tile gradient. */
    val top: Color,
    /** Bottom-right of the tile gradient. */
    val bottom: Color,
)

/**
 * The shared overlay. These values are the whole family resemblance, so they are
 * constants: change one and every icon in the app changes with it.
 */
private val OverlayWash = Color.White.copy(alpha = 0.24f)
private val OverlayHairline = Color.White.copy(alpha = 0.22f)
private const val TileRadiusRatio = 0.30f
private const val GlyphRatio = 0.54f

/**
 * The Genres glyph: his crop's four-lobed burst, not one of the stock glyphs. The stock
 * candidates were a music note (the old tile) and a three-star sparkle, and neither is the
 * shape he drew, so this is the shape itself: four blunt, rounded lobes on the diagonals,
 * set slightly off axis, joined by soft waists rather than the sharp points a four-curve
 * star gives. It is a single filled path, so the tile's tint colours it like every other
 * glyph in the set.
 *
 * The outline is a polar curve, r = 4.1 + 5.9 * |cos(2t - 90 deg)|^0.8, sampled every
 * 3.75 degrees and normalised into the 24dp box. That keeps the lobes round at every size
 * instead of picking up corners where control points would meet.
 */
private val GenreBurstOutline: FloatArray = floatArrayOf(
        16.21f, 13.21f, 17.28f, 13.90f, 17.97f, 14.60f, 18.49f, 15.34f, 18.85f, 16.12f, 19.08f, 16.91f,
        19.16f, 17.70f, 19.11f, 18.46f, 18.94f, 19.19f, 18.65f, 19.85f, 18.25f, 20.44f, 17.75f, 20.94f,
        17.18f, 21.34f, 16.54f, 21.62f, 15.85f, 21.77f, 15.14f, 21.80f, 14.42f, 21.69f, 13.71f, 21.46f,
        13.04f, 21.09f, 12.41f, 20.60f, 11.86f, 19.99f, 11.40f, 19.27f, 11.04f, 18.44f, 10.81f, 17.49f,
        10.79f, 16.21f, 10.10f, 17.28f, 9.40f, 17.97f, 8.66f, 18.49f, 7.88f, 18.85f, 7.09f, 19.08f,
        6.30f, 19.16f, 5.54f, 19.11f, 4.81f, 18.94f, 4.15f, 18.65f, 3.56f, 18.25f, 3.06f, 17.75f,
        2.66f, 17.18f, 2.38f, 16.54f, 2.23f, 15.85f, 2.20f, 15.14f, 2.31f, 14.42f, 2.54f, 13.71f,
        2.91f, 13.04f, 3.40f, 12.41f, 4.01f, 11.86f, 4.73f, 11.40f, 5.56f, 11.04f, 6.51f, 10.81f,
        7.79f, 10.79f, 6.72f, 10.10f, 6.03f, 9.40f, 5.51f, 8.66f, 5.15f, 7.88f, 4.92f, 7.09f,
        4.84f, 6.30f, 4.89f, 5.54f, 5.06f, 4.81f, 5.35f, 4.15f, 5.75f, 3.56f, 6.25f, 3.06f,
        6.82f, 2.66f, 7.46f, 2.38f, 8.15f, 2.23f, 8.86f, 2.20f, 9.58f, 2.31f, 10.29f, 2.54f,
        10.96f, 2.91f, 11.59f, 3.40f, 12.14f, 4.01f, 12.60f, 4.73f, 12.96f, 5.56f, 13.19f, 6.51f,
        13.21f, 7.79f, 13.90f, 6.72f, 14.60f, 6.03f, 15.34f, 5.51f, 16.12f, 5.15f, 16.91f, 4.92f,
        17.70f, 4.84f, 18.46f, 4.89f, 19.19f, 5.06f, 19.85f, 5.35f, 20.44f, 5.75f, 20.94f, 6.25f,
        21.34f, 6.82f, 21.62f, 7.46f, 21.77f, 8.15f, 21.80f, 8.86f, 21.69f, 9.58f, 21.46f, 10.29f,
        21.09f, 10.96f, 20.60f, 11.59f, 19.99f, 12.14f, 19.27f, 12.60f, 18.44f, 12.96f, 17.49f, 13.19f
)
private val GenreBurst: ImageVector = ImageVector.Builder(
    name = "GenreBurst",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(GenreBurstOutline[0], GenreBurstOutline[1])
        var i = 2
        while (i < GenreBurstOutline.size) {
            lineTo(GenreBurstOutline[i], GenreBurstOutline[i + 1])
            i += 2
        }
        close()
    }
}.build()

object SevenIcons {

    // Library and playback
    val Library = SevenIcon("Library", Icons.Rounded.LibraryMusic, Color(0xFF5B9CFF), Color(0xFF1F6FD0))
    // The four Quick Access glyphs follow his crop exactly, not the file's summary line:
    // a filled person, a filled ringed disc, a filled four-lobed burst, and an outlined
    // folder. The file's own rule is that the crops win where the two disagree.
    val Artists = SevenIcon("Artists", Icons.Rounded.Person, Color(0xFFFFA57A), Color(0xFFE04A38))
    val Albums = SevenIcon("Albums", Icons.Rounded.Album, Color(0xFFB07BFF), Color(0xFF4B57E8))
    val Playlists = SevenIcon("Playlists", Icons.AutoMirrored.Rounded.PlaylistPlay, Color(0xFF9BE86B), Color(0xFF2FA85A))
    val Queue = SevenIcon("Queue", Icons.AutoMirrored.Rounded.QueueMusic, Color(0xFFB06BFF), Color(0xFF7322C8))
    val Folders = SevenIcon("Folders", Icons.Outlined.Folder, Color(0xFFFFC24B), Color(0xFFE0761A))
    val Genres = SevenIcon("Genres", GenreBurst, Color(0xFF7FE3D0), Color(0xFF1E9E8B))

    // Playback tools
    val Equalizer = SevenIcon("Equalizer", Icons.Rounded.Equalizer, Color(0xFF4BD4FF), Color(0xFF1673E6))
    val AudioEffects = SevenIcon("Audio FX", Icons.Rounded.GraphicEq, Color(0xFFFF6FA8), Color(0xFFC8256B))
    val SleepTimer = SevenIcon("Sleep", Icons.Rounded.Bedtime, Color(0xFF8F9BFF), Color(0xFF3944C8))
    val Playback = SevenIcon("Playback", Icons.Rounded.PlayCircle, Color(0xFFFFB05C), Color(0xFFD4501A))
    val Gapless = SevenIcon("Gapless", Icons.Rounded.Speed, Color(0xFFFFD35C), Color(0xFFC79A12))

    // App
    val Settings = SevenIcon("Settings", Icons.Rounded.Settings, Color(0xFF8FA3C9), Color(0xFF43597F))
    val Appearance = SevenIcon("Appearance", Icons.Rounded.Palette, Color(0xFFFF9AD5), Color(0xFF8B3BE8))
    val About = SevenIcon("About", Icons.Rounded.Info, Color(0xFF5BE3C4), Color(0xFF0E9A72))
    val Permissions = SevenIcon("Permissions", Icons.Rounded.Security, Color(0xFF8AD8A0), Color(0xFF2C7A4B))
    val ShortClips = SevenIcon("Short clips", Icons.Rounded.FolderOff, Color(0xFFC9A8FF), Color(0xFF6B4BC8))

    // Navigation
    val Home = SevenIcon("Home", Icons.Rounded.Home, Color(0xFF8B7BFF), Color(0xFF3B5BE8))
    val Search = SevenIcon("Search", Icons.Rounded.Search, Color(0xFF54E0E0), Color(0xFF12A0A8))
    val More = SevenIcon("More", Icons.Rounded.MoreHoriz, Color(0xFFA6B4D6), Color(0xFF5A6B93))

    /** Every icon in the set, in the order the icon board shows them. */
    val all: List<SevenIcon> = listOf(
        Settings, Queue, Folders, Equalizer,
        AudioEffects, SleepTimer, Appearance, About,
        Library, Artists, Albums, Genres, Playlists,
        Home, Search, More, Playback,
        Permissions, ShortClips, Gapless,
    )
}

/**
 * One icon, drawn through the shared overlay. [size] is the tile side; the glyph
 * and the radius scale with it, so a row icon and a Quick Access tile are the
 * same object at two sizes.
 */
@Composable
fun SevenIconTile(
    icon: SevenIcon,
    size: Dp,
    modifier: Modifier = Modifier,
    glyphRatio: Float = GlyphRatio,
    contentDescription: String? = null,
) {
    val shape = RoundedCornerShape(size * TileRadiusRatio)
    Box(
        modifier
            .size(size)
            .background(
                brush = Brush.linearGradient(listOf(icon.top, icon.bottom)),
                shape = shape,
            )
            .border(width = 1.dp, color = OverlayHairline, shape = shape),
        contentAlignment = Alignment.Center,
    ) {
        // The shared wash: light falls the same way on every icon in the set.
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(OverlayWash, Color.Transparent, Color.Transparent),
                    ),
                    shape = shape,
                )
        )
        Icon(
            imageVector = icon.glyph,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(size * glyphRatio),
        )
    }
}
