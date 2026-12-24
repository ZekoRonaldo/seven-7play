package com.seven.play7.screenshots

import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import com.seven.play7.data.Track
import com.seven.play7.playback.PlayerUiState
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.screens.HomeContent
import com.seven.play7.ui.screens.LibraryContent
import com.seven.play7.ui.screens.LyricsContent
import com.seven.play7.ui.screens.QueueContent
import com.seven.play7.ui.screens.SearchContent
import com.seven.play7.ui.screens.TrackListContent
import com.seven.play7.ui.theme.Seven7PlayTheme
import com.seven.play7.ui.viewmodel.LibraryUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The parts of the spec's M6 checklist that a render can settle: the greeting on the
 * narrowest and widest phones at normal and large system font, permission denied,
 * the empty states of every list, and Arabic titles in a right-to-left layout.
 *
 * Dark, because that is the theme the app runs in.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class MilestoneSixScreenShots {

    @get:Rule
    val compose = createComposeRule()

    private fun track(id: Long, title: String, artist: String, album: String) = Track(
        id, title, artist, album, (id + 10).toInt(), 204_000,
        Uri.parse("content://media/external/audio/media/$id"),
        "/storage/emulated/0/Music/$title.mp3", "/storage/emulated/0/Music",
        id.toInt(), 2017, "audio/mpeg", 320_000, 44_100, 8_500_000, "Rock",
    )

    private val sampleTracks = listOf(
        track(1, "Believer", "Imagine Dragons", "Evolve"),
        track(2, "Starboy", "The Weeknd", "Starboy"),
        track(3, "Fix You", "Coldplay", "X&Y"),
    )

    /** Long Arabic titles, the case the spec asks about by name. */
    private val arabicTracks = listOf(
        track(11, "أغنية الليل الطويلة جداً", "فرقة موسيقية عربية", "ألبوم الأول"),
        track(12, "نجوم في السماء", "مطرب مشهور", "ألبوم الثاني"),
        track(13, "قلبي ينبض", "فنانة معروفة", "ألبوم الثالث"),
    )

    private fun shoot(
        name: String,
        fontScale: Float = 1f,
        rtl: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        compose.setContent {
            val base = LocalDensity.current
            Seven7PlayTheme(theme = com.seven.play7.ui.theme.AuroraThemeName.DARK_NEON) {
                CompositionLocalProvider(
                    LocalDensity provides Density(base.density, fontScale),
                    LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                ) {
                    AuroraBackground { content() }
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    private fun home(recent: List<Track> = sampleTracks, denied: Boolean = false) = @Composable {
        HomeContent(
            state = LibraryUiState(tracks = recent, permissionDenied = denied),
            recent = recent,
            onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
            onFolders = {}, onScan = {}, onPlayTrack = {},
        )
    }

    // ---- The greeting: narrowest and widest phone, normal and large system font ----

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
    fun greetingOnTheNarrowestPhone() = shoot("m6_greeting_320", content = home())

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
    fun greetingOnTheNarrowestPhoneLargeFont() =
        shoot("m6_greeting_320_large", fontScale = 1.5f, content = home())

    @Test
    @Config(sdk = [34], qualifiers = "w480dp-h1000dp-xhdpi")
    fun greetingOnTheWidestPhone() = shoot("m6_greeting_480", content = home())

    @Test
    @Config(sdk = [34], qualifiers = "w480dp-h1000dp-xhdpi")
    fun greetingOnTheWidestPhoneLargeFont() =
        shoot("m6_greeting_480_large", fontScale = 1.5f, content = home())

    // ---- Permission denied, and no music at all ----

    @Test
    fun permissionDenied() = shoot("m6_permission_denied", content = home(recent = emptyList(), denied = true))

    @Test
    fun noMusicAtAll() = shoot("m6_empty_home", content = home(recent = emptyList()))

    @Test
    fun emptyLibrary() = shoot("m6_empty_library") {
        LibraryContent(
            state = LibraryUiState(),
            favoriteIds = emptyList(),
            onSort = {}, onPlay = {}, onMenu = {}, onPlayNext = {}, onAddToQueue = {},
            onToggleFavorite = {}, onPlaylists = {}, onAlbum = {}, onArtist = {}, onGenre = {}, onFolder = {},
        )
    }

    @Test
    fun emptySearch() = shoot("m6_empty_search") {
        SearchContent(
            query = "zzz",
            tracks = emptyList(),
            onQueryChange = {}, onClear = {}, onPlay = {}, onMenu = {},
        )
    }

    @Test
    fun emptyQueue() = shoot("m6_empty_queue") {
        QueueContent(
            queue = emptyList(),
            current = null,
            player = PlayerUiState(),
            onBack = {}, onMore = {}, onClear = {}, onPlayIndex = {}, onRemove = {}, onMove = { _, _ -> },
            onOpenPlayer = {}, onToggle = {}, onSave = {},
        )
    }

    @Test
    fun emptyPlaylist() = shoot("m6_empty_playlist") {
        TrackListContent(
            title = "Road Trip",
            tracks = emptyList(),
            onBack = {}, onPlay = {}, onMenu = {},
        )
    }

    @Test
    fun lyricsWithNothingToShow() = shoot("m6_empty_lyrics") {
        LyricsContent(
            track = sampleTracks.first(),
            lyrics = null,
            positionMs = 0,
            durationMs = 204_000,
            onBack = {}, onQueue = {}, onShare = {}, onSeek = {},
        )
    }

    // ---- Arabic titles in a right-to-left layout ----

    @Test
    fun arabicLibraryInRtl() = shoot("m6_rtl_arabic_library", rtl = true) {
        LibraryContent(
            state = LibraryUiState(tracks = arabicTracks),
            favoriteIds = listOf(11L),
            onSort = {}, onPlay = {}, onMenu = {}, onPlayNext = {}, onAddToQueue = {},
            onToggleFavorite = {}, onPlaylists = {}, onAlbum = {}, onArtist = {}, onGenre = {}, onFolder = {},
        )
    }

    @Test
    fun arabicHomeInRtl() = shoot("m6_rtl_arabic_home", rtl = true, content = home(recent = arabicTracks))
}
