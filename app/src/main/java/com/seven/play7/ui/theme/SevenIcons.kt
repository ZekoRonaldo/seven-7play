package com.seven.play7.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Person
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
import androidx.compose.ui.graphics.vector.ImageVector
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

object SevenIcons {

    // Library and playback
    val Library = SevenIcon("Library", Icons.Rounded.LibraryMusic, Color(0xFF5B9CFF), Color(0xFF1F6FD0))
    // The four Quick Access glyphs are the outlined forms, as the instructions file says
    // ("Material Symbols Rounded, outlined"). They used to be the filled set, which read as
    // the old icons next to his crop.
    val Artists = SevenIcon("Artists", Icons.Outlined.Person, Color(0xFFFFA57A), Color(0xFFE04A38))
    val Albums = SevenIcon("Albums", Icons.Outlined.Album, Color(0xFFB07BFF), Color(0xFF4B57E8))
    val Playlists = SevenIcon("Playlists", Icons.AutoMirrored.Rounded.PlaylistPlay, Color(0xFF9BE86B), Color(0xFF2FA85A))
    val Queue = SevenIcon("Queue", Icons.AutoMirrored.Rounded.QueueMusic, Color(0xFFB06BFF), Color(0xFF7322C8))
    val Folders = SevenIcon("Folders", Icons.Outlined.Folder, Color(0xFFFFC24B), Color(0xFFE0761A))
    val Genres = SevenIcon("Genres", Icons.Outlined.AutoAwesome, Color(0xFF7FE3D0), Color(0xFF1E9E8B))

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
        Library, Artists, Albums, Playlists,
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
