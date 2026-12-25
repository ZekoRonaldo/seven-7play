package com.seven.play7.screenshots

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import com.seven.play7.R
import com.seven.play7.data.AppSettings
import com.seven.play7.data.Track
import com.seven.play7.playback.PlayerUiState
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraBottomNav
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.components.MiniPlayer
import com.seven.play7.ui.components.SongRow
import com.seven.play7.ui.components.NavTab
import com.seven.play7.ui.screens.GreetingCard
import com.seven.play7.ui.screens.HomeContent
import com.seven.play7.ui.screens.LibraryContent
import com.seven.play7.ui.screens.MoreContent
import com.seven.play7.ui.screens.NowPlayingContent
import com.seven.play7.ui.screens.QueueContent
import com.seven.play7.ui.screens.SearchContent
import com.seven.play7.ui.screens.SettingsContent
import com.seven.play7.ui.screens.TrackList
import com.seven.play7.ui.theme.Seven7PlayTheme
import com.seven.play7.ui.viewmodel.LibraryUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Every screen laid out right to left, which is how his phone runs when the system
 * language is Arabic. Only Home and Library had a right-to-left frame before.
 *
 * The titles are Arabic with Latin inside them, the mix his library actually has.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class RtlScreenShots {

    @get:Rule
    val compose = createComposeRule()

    private fun track(id: Long, title: String, artist: String, album: String) = Track(
        id, title, artist, album, id + 10, 204_000L,
        Uri.parse("content://media/external/audio/media/$id"),
        "/storage/emulated/0/Music/$title.mp3", "/storage/emulated/0/Music",
        id.toInt(), 2017, "audio/mpeg", 320_000, 44_100, 8_500_000L, "Rock",
    )

    private val tracks = listOf(
        track(1, "\u062D\u0628\u064A\u0628\u064A Ya Habibi", "Amr Diab", "Tamally Maak"),
        track(2, "Starboy \u0646\u062C\u0645", "The Weeknd", "Starboy"),
        track(3, "\u0623\u063A\u0646\u064A\u0629 Fix You", "Coldplay", "X&Y"),
    )

    private val player = PlayerUiState(
        connected = true, trackId = 1, title = tracks[0].title, artist = tracks[0].artist,
        isPlaying = true, positionMs = 102_000, durationMs = 204_000,
    )

    private fun shoot(name: String, content: @Composable () -> Unit) {
        compose.setContent {
            val base = LocalDensity.current
            Seven7PlayTheme(theme = com.seven.play7.ui.theme.AuroraThemeName.DARK_NEON) {
                CompositionLocalProvider(
                    LocalDensity provides Density(base.density, 1f),
                    LocalLayoutDirection provides LayoutDirection.Rtl,
                ) {
                    AuroraBackground { content() }
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    /**
     * Same as [shoot], but at a chosen width and font scale: the narrowest phone in use with
     * the largest system font, which is where a long string has the least room.
     */
    private fun shootAt(name: String, width: Dp, fontScale: Float, content: @Composable () -> Unit) {
        compose.setContent {
            val base = LocalDensity.current
            Seven7PlayTheme(theme = com.seven.play7.ui.theme.AuroraThemeName.DARK_NEON) {
                CompositionLocalProvider(
                    LocalDensity provides Density(base.density, fontScale),
                    LocalLayoutDirection provides LayoutDirection.Rtl,
                ) {
                    AuroraBackground {
                        Box(Modifier.width(width).fillMaxHeight()) { content() }
                    }
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    /**
     * The row he photographed on his phone: a long Arabic title ending in Latin and a pipe,
     * with the duration on the other side. The pipe used to lay out past the end of the
     * title's box and sit against the time.
     */
    @Test
    fun rowArabicTitleEndingInAPipe() = shoot("rtl_row_arabic_title_then_time") {
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SongRow(
                title = "2025 |  \u0623\u063A\u0646\u064A\u0629 \u062A\u0630\u0643\u0627\u0631\u064A\u0629 - \u062D\u0641\u0644\u0629 \u0627\u0644\u0639\u064A\u062F - \u0623\u062D\u0645\u062F \u0627\u0644\u0639\u0648\u0636\u064A & \u0631\u062D\u0645\u0629 \u0645\u062D\u0633\u0646",
                artist = "\u0623\u062D\u0645\u062F \u0627\u0644\u0639\u0648\u0636\u064A & \u0631\u062D\u0645\u0629 \u0645\u062D\u0633\u0646",
                artwork = null,
                trailingText = "3:07",
                artistFirst = true,
                container = true,
            )
            SongRow(
                title = "\u0623\u063A\u0646\u064A\u0629 \u062A\u0630\u0643\u0627\u0631\u064A\u0629 - \u062D\u0641\u0644\u0629 \u0627\u0644\u0639\u064A\u062F 2025 |",
                artist = "Amr Diab",
                artwork = null,
                trailingText = "3:07",
                artistFirst = true,
                container = true,
            )
            SongRow(
                title = "Starboy \u0646\u062C\u0645 |",
                artist = "The Weeknd",
                artwork = null,
                trailingText = "12:34",
                artistFirst = true,
                container = true,
            )
        }
    }

    @Test
    fun greetingNarrowLargeFont() = shootAt("rtl_greeting_narrow_large_font", 320.dp, 1.5f) {
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GreetingCard(R.string.greeting_morning)
            GreetingCard(R.string.greeting_afternoon)
            GreetingCard(R.string.greeting_evening)
            GreetingCard(R.string.greeting_night)
        }
    }

    @Test
    fun homeNarrowLargeFont() = shootAt("rtl_home_narrow_large_font", 320.dp, 1.5f) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                HomeContent(
                    state = LibraryUiState(tracks = tracks),
                    recent = tracks,
                    recentlyAdded = tracks,
                    mostPlayed = tracks.take(2),
                    onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
                    onFolders = {}, onScan = {}, onPlayTrack = {},
                )
            }
            AuroraBottomNav(selected = NavTab.HOME, onSelect = {})
        }
    }

    @Test
    fun home() = shoot("rtl_home") {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                HomeContent(
                    state = LibraryUiState(tracks = tracks),
                    recent = tracks,
                    recentlyAdded = tracks,
                    mostPlayed = tracks.take(2),
                    onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
                    onFolders = {}, onScan = {}, onPlayTrack = {},
                )
            }
            AuroraBottomNav(selected = NavTab.HOME, onSelect = {})
        }
    }

    @Test
    fun library() = shoot("rtl_library") {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                LibraryContent(
                    state = LibraryUiState(tracks = tracks),
                    favoriteIds = listOf(1L),
                    onSort = {}, onPlay = {}, onMenu = {}, onPlayNext = {}, onAddToQueue = {},
                    onToggleFavorite = {}, onPlaylists = {}, onAlbum = {}, onArtist = {}, onGenre = {}, onFolder = {},
                )
            }
            AuroraBottomNav(selected = NavTab.LIBRARY, onSelect = {})
        }
    }

    @Test
    fun search() = shoot("rtl_search") {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                SearchContent(query = "\u062D\u0628", tracks = tracks, onQueryChange = {}, onClear = {}, onPlay = {}, onMenu = {})
            }
            AuroraBottomNav(selected = NavTab.SEARCH, onSelect = {})
        }
    }

    @Test
    fun more() = shoot("rtl_more") {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                MoreContent(
                    onSettings = {}, onQueue = {}, onFolders = {}, onEqualizer = {}, onEffects = {},
                    onSleepTimer = {}, onAppearance = {}, onAbout = {}, onLibrary = {},
                )
            }
            AuroraBottomNav(selected = NavTab.MORE, onSelect = {})
        }
    }

    @Test
    fun settings() = shoot("rtl_settings") {
        SettingsContent(
            settings = AppSettings(),
            versionName = com.seven.play7.BuildConfig.VERSION_NAME,
            onBack = {}, onSearch = {}, onAppearance = {}, onPlayback = {},
            onAudio = {}, onEngine = {}, onPermissions = {}, onSleepTimer = {},
            onAbout = {}, onGapless = {}, onIgnoreShortClips = {}, onExcludedFolders = {},
        )
    }

    @Test
    fun player() = shoot("rtl_player") {
        NowPlayingContent(
            player = player,
            track = tracks[0],
            onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
            onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
        )
    }

    @Test
    fun queue() = shoot("rtl_queue") {
        QueueContent(
            queue = tracks,
            current = tracks[0],
            player = player,
            onBack = {}, onMore = {}, onClear = {}, onPlayIndex = {}, onRemove = {}, onMove = { _, _ -> },
            onOpenPlayer = {}, onToggle = {}, onSave = {},
        )
    }

    @Test
    fun playlistDetail() = shoot("rtl_playlist_detail") {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(title = "\u0631\u062D\u0644\u0629 Road Trip", onBack = {})
            TrackList(
                tracks = tracks,
                onPlay = {}, onMenu = {}, isFavorite = { it.id == 1L }, onToggleFavorite = {},
                onAddToPlaylist = {}, keyFor = { index -> index }, onMove = { _, _ -> },
            )
        }
    }

    @Test
    fun miniPlayerOverHome() = shoot("rtl_mini_player") {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                HomeContent(
                    state = LibraryUiState(tracks = tracks),
                    recent = tracks,
                    onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
                    onFolders = {}, onScan = {}, onPlayTrack = {},
                )
            }
            MiniPlayer(
                title = tracks[0].title, artist = tracks[0].artist, artwork = null,
                isPlaying = true, progress = 0.4f, onToggle = {}, onClick = {},
            )
            AuroraBottomNav(selected = NavTab.HOME, onSelect = {})
        }
    }
}
