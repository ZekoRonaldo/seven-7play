package com.seven.play7.screenshots

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import com.seven.play7.data.AppSettings
import com.seven.play7.data.Track
import com.seven.play7.data.db.PlaylistWithCount
import com.seven.play7.playback.PlayerUiState
import com.seven.play7.ui.components.AddToPlaylistDialog
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraBottomNav
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.components.MiniPlayer
import com.seven.play7.ui.components.NavTab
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
 * Every screen that ships gets a frame here, including the ones behind a tap:
 * playlist detail, the mini player and the add-to-playlist dialog had no frame at
 * all, which is how the broken Search screen reached a build.
 *
 * Then the same screens at 320dp with a 1.5x system font, the width and scale where
 * labels used to collapse into ellipses.
 *
 * Dark throughout, because that is the theme the app runs in.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class EveryScreenScreenShots {

    @get:Rule
    val compose = createComposeRule()

    private fun track(id: Long, title: String, artist: String, album: String) = Track(
        id, title, artist, album, id + 10, 204_000L,
        Uri.parse("content://media/external/audio/media/$id"),
        "/storage/emulated/0/Music/$title.mp3", "/storage/emulated/0/Music",
        id.toInt(), 2017, "audio/mpeg", 320_000, 44_100, 8_500_000L, "Rock",
    )

    private val sampleTracks = listOf(
        track(1, "Believer", "Imagine Dragons", "Evolve"),
        track(2, "Starboy", "The Weeknd", "Starboy"),
        track(3, "Fix You", "Coldplay", "X&Y"),
    )

    // His library is Latin and Arabic in the same title. A Latin-first title that
    // ends in Arabic lays out flush at the column edge, so it used to reach the
    // duration and the mini player's button. This case is here for good.
    private val mixedTracks = listOf(
        track(11, "Habibi \u062D\u0628\u064A\u0628\u064A", "Amr Diab", "Tamally Maak"),
        track(12, "Ya Lail Ya Lail Ya Lail \u064A\u0627 \u0644\u064A\u0644 \u064A\u0627 \u0644\u064A\u0644 \u064A\u0627 \u0644\u064A\u0644", "Sherine", "Sabri Aalil"),
        track(13, "\u0623\u063A\u0646\u064A\u0629 \u0637\u0648\u064A\u0644\u0629 \u062C\u062F\u0627 \u0644\u0644\u063A\u0627\u064A\u0629 \u0648\u0627\u0644\u0639\u0646\u0648\u0627\u0646 \u0645\u062E\u062A\u0644\u0641", "Fairuz", "Album"),
        track(14, "This Is A Very Long Latin Title That Should End In An Ellipsis", "Someone", "Album"),
    )

    private fun shoot(name: String, fontScale: Float = 1f, content: @Composable () -> Unit) {
        compose.setContent {
            val base = LocalDensity.current
            Seven7PlayTheme(theme = com.seven.play7.ui.theme.AuroraThemeName.DARK_NEON) {
                CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale)) {
                    AuroraBackground { content() }
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    // ---- The screens that had no frame before ----

    @Composable
    private fun playlistDetail() {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(title = "Road Trip", onBack = {})
            TrackList(
                tracks = sampleTracks,
                onPlay = {},
                onMenu = {},
                isFavorite = { it.id == 1L },
                onToggleFavorite = {},
                onAddToPlaylist = {},
                keyFor = { index -> index },
                onMove = { _, _ -> },
            )
        }
    }

    @Test
    fun playlistDetailScreen() = shoot("15_playlist_detail", content = { playlistDetail() })

    @Test
    fun miniPlayerOverTheLibrary() = shoot("16_mini_player") {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                LibraryContent(
                    state = LibraryUiState(tracks = sampleTracks),
                    favoriteIds = listOf(1L),
                    onSort = {}, onPlay = {}, onMenu = {}, onPlayNext = {}, onAddToQueue = {},
                    onToggleFavorite = {}, onPlaylists = {}, onAlbum = {}, onArtist = {}, onGenre = {}, onFolder = {},
                )
            }
            MiniPlayer(
                title = "Believer",
                artist = "Imagine Dragons",
                artwork = null,
                isPlaying = true,
                progress = 0.42f,
                onToggle = {},
                onClick = {},
            )
            AuroraBottomNav(selected = NavTab.LIBRARY, onSelect = {})
        }
    }

    @Test
    fun addToPlaylistDialog() = shoot("17_add_to_playlist_dialog") {
        Box(Modifier.fillMaxSize()) {
            LibraryContent(
                state = LibraryUiState(tracks = sampleTracks),
                favoriteIds = listOf(1L),
                onSort = {}, onPlay = {}, onMenu = {}, onPlayNext = {}, onAddToQueue = {},
                onToggleFavorite = {}, onPlaylists = {}, onAlbum = {}, onArtist = {}, onGenre = {}, onFolder = {},
            )
            AddToPlaylistDialog(
                track = sampleTracks.first(),
                playlists = listOf(
                    PlaylistWithCount(1, "Road Trip", 12),
                    PlaylistWithCount(2, "Late Night", 4),
                ),
                onPick = {}, onCreate = {}, onDismiss = {},
            )
        }
    }

    /** A cover for the harness, since content:// artwork does not load in a frame. */
    private fun cover(): android.graphics.Bitmap {
        val bitmap = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val paint = android.graphics.Paint()
        paint.shader = android.graphics.LinearGradient(
            0f, 0f, 64f, 64f,
            intArrayOf(0xFF2B1B6B.toInt(), 0xFF8C71FC.toInt(), 0xFFFF7BD1.toInt()),
            null,
            android.graphics.Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, 64f, 64f, paint)
        return bitmap
    }

    private val playerState = PlayerUiState(
        connected = true, trackId = 1, title = "Believer", artist = "Imagine Dragons",
        isPlaying = true, positionMs = 102_000, durationMs = 204_000,
    )

    @Test
    fun nowPlayingWithCover() = shoot("19_now_playing_with_cover") {
        NowPlayingContent(
            player = playerState,
            track = sampleTracks.first(),
            onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
            onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
            artwork = cover(),
        )
    }

    @Test
    fun nowPlayingWithoutCover() = shoot("20_now_playing_no_cover") {
        NowPlayingContent(
            player = playerState,
            track = null,
            onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
            onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
        )
    }

    @Test
    fun homeWithAllFourRows() = shoot("21_home_all_rows") {
        // One recent track so Recently Added and Most Played are in the frame too,
        // rather than below the fold.
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                HomeContent(
                    state = LibraryUiState(tracks = sampleTracks),
                    recent = sampleTracks.take(1),
                    recentlyAdded = sampleTracks.reversed(),
                    mostPlayed = sampleTracks.take(2),
                    onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
                    onFolders = {}, onScan = {}, onPlayTrack = {},
                )
            }
            AuroraBottomNav(selected = NavTab.HOME, onSelect = {})
        }
    }

    @Test
    fun recentlyPlayedWithMixedTitles() = shoot("18_mixed_titles_home") {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                HomeContent(
                    state = LibraryUiState(tracks = mixedTracks),
                    recent = mixedTracks,
                    onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
                    onFolders = {}, onScan = {}, onPlayTrack = {},
                )
            }
            MiniPlayer(
                title = mixedTracks[1].title,
                artist = mixedTracks[1].artist,
                artwork = null,
                isPlaying = true,
                progress = 0.4f,
                onToggle = {},
                onClick = {},
            )
            AuroraBottomNav(selected = NavTab.HOME, onSelect = {})
        }
    }

    // ---- The same screens at 320dp with a 1.5x system font ----

    private fun home() = @Composable {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                HomeContent(
                    state = LibraryUiState(tracks = sampleTracks),
                    recent = sampleTracks,
                    // The two rows this batch added, so the frame shows them.
                    recentlyAdded = sampleTracks.reversed(),
                    mostPlayed = sampleTracks.take(2),
                    onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
                    onFolders = {}, onScan = {}, onPlayTrack = {},
                )
            }
            AuroraBottomNav(selected = NavTab.HOME, onSelect = {})
        }
    }

    private fun library() = @Composable {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                LibraryContent(
                    state = LibraryUiState(tracks = sampleTracks),
                    favoriteIds = listOf(1L),
                    onSort = {}, onPlay = {}, onMenu = {}, onPlayNext = {}, onAddToQueue = {},
                    onToggleFavorite = {}, onPlaylists = {}, onAlbum = {}, onArtist = {}, onGenre = {}, onFolder = {},
                )
            }
            AuroraBottomNav(selected = NavTab.LIBRARY, onSelect = {})
        }
    }

    private fun search() = @Composable {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                SearchContent(
                    query = "bel",
                    tracks = sampleTracks,
                    onQueryChange = {}, onClear = {}, onPlay = {}, onMenu = {},
                )
            }
            AuroraBottomNav(selected = NavTab.SEARCH, onSelect = {})
        }
    }

    private fun settings() = @Composable {
        SettingsContent(
            settings = AppSettings(),
            versionName = com.seven.play7.BuildConfig.VERSION_NAME,
            onBack = {}, onSearch = {}, onAppearance = {}, onPlayback = {},
            onAudio = {}, onEngine = {}, onPermissions = {}, onSleepTimer = {},
            onAbout = {}, onGapless = {}, onIgnoreShortClips = {}, onExcludedFolders = {},
        )
    }

    private fun more() = @Composable {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                MoreContent(
                    onSettings = {}, onQueue = {}, onFolders = {},
                    onEqualizer = {}, onEffects = {}, onSleepTimer = {}, onAppearance = {},
                    onAbout = {}, onLibrary = {},
                )
            }
            AuroraBottomNav(selected = NavTab.MORE, onSelect = {})
        }
    }

    private fun player() = @Composable {
        NowPlayingContent(
            player = PlayerUiState(
                connected = true, trackId = 1, title = "Believer", artist = "Imagine Dragons",
                isPlaying = true, positionMs = 102_000, durationMs = 204_000,
            ),
            track = sampleTracks.first(),
            onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
            onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
        )
    }

    private fun queue() = @Composable {
        QueueContent(
            queue = sampleTracks,
            current = sampleTracks.first(),
            player = PlayerUiState(trackId = 1, isPlaying = true, positionMs = 102_000, durationMs = 204_000),
            onBack = {}, onMore = {}, onClear = {}, onPlayIndex = {}, onRemove = {}, onMove = { _, _ -> },
            onOpenPlayer = {}, onToggle = {}, onSave = {},
        )
    }

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
    fun narrowHome() = shoot("narrow_home", fontScale = 1.5f, content = home())

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
    fun narrowSearch() = shoot("narrow_search", fontScale = 1.5f, content = search())

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
    fun narrowLibrary() = shoot("narrow_library", fontScale = 1.5f, content = library())

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
    fun narrowSettings() = shoot("narrow_settings", fontScale = 1.5f, content = settings())

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
    fun narrowMore() = shoot("narrow_more", fontScale = 1.5f, content = more())

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
    fun narrowPlayer() = shoot("narrow_player", fontScale = 1.5f, content = player())

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
    fun narrowQueue() = shoot("narrow_queue", fontScale = 1.5f, content = queue())

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
    fun narrowPlaylistDetail() = shoot("narrow_playlist_detail", fontScale = 1.5f, content = { playlistDetail() })
}
