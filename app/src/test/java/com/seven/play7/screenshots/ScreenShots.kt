package com.seven.play7.screenshots

import android.net.Uri
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.seven.play7.data.Track
import com.seven.play7.playback.PlayerUiState
import com.seven.play7.ui.screens.AboutContent
import com.seven.play7.ui.screens.AudioInfoContent
import com.seven.play7.ui.screens.HomeContent
import com.seven.play7.data.db.PlaylistEntity
import com.seven.play7.ui.screens.NowPlayingContent
import com.seven.play7.ui.screens.LibraryContent
import com.seven.play7.ui.screens.PlaylistsContent
import com.seven.play7.ui.screens.QueueContent
import com.seven.play7.ui.screens.SleepTimerContent
import com.seven.play7.ui.screens.SplashScreen
import com.seven.play7.ui.theme.Seven7PlayTheme
import com.seven.play7.ui.viewmodel.LibraryUiState
import org.junit.Assume
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders real screens with representative data. Run with -PwithScreenshots in CI;
 * the images land in app/build/screenshots and are compared against the design crops.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class ScreenShots {

    @get:Rule
    val compose = createComposeRule()

    @Before
    fun onlyWhenRequested() {
        Assume.assumeTrue(System.getProperty("seven.screenshots") == "true")
    }

    private val sampleTracks = listOf(
        Track(1, "Believer", "Imagine Dragons", "Evolve", 11, 204_000, Uri.parse("content://media/external/audio/media/1"), "/storage/emulated/0/Music/Believer.mp3", "/storage/emulated/0/Music", 1, 2017, "audio/mpeg", 320_000, 44_100, 8_500_000, "Rock"),
        Track(2, "Starboy", "The Weeknd", "Starboy", 12, 230_000, Uri.parse("content://media/external/audio/media/2"), "/storage/emulated/0/Music/Starboy.mp3", "/storage/emulated/0/Music", 2, 2016, "audio/mpeg", 320_000, 44_100, 9_100_000, "R&B"),
        Track(3, "Fix You", "Coldplay", "X&Y", 13, 295_000, Uri.parse("content://media/external/audio/media/3"), "/storage/emulated/0/Music/Fix You.mp3", "/storage/emulated/0/Music", 3, 2005, "audio/mpeg", 320_000, 44_100, 11_200_000, "Rock"),
    )

    @Test
    fun home() {
        compose.setContent {
            Seven7PlayTheme {
                HomeContent(
                    state = LibraryUiState(tracks = sampleTracks),
                    recent = sampleTracks,
                    onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
                    onFolders = {}, onScan = {}, onPlayTrack = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/02_home.png")
    }

    @Test
    fun nowPlaying() {
        compose.setContent {
            Seven7PlayTheme {
                NowPlayingContent(
                    player = PlayerUiState(
                        connected = true,
                        trackId = 1,
                        title = "Believer",
                        artist = "Imagine Dragons",
                        isPlaying = true,
                        positionMs = 102_000,
                        durationMs = 204_000,
                    ),
                    track = sampleTracks.first(),
                    onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
                    onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/03_now_playing.png")
    }

    @Test
    fun about() {
        compose.setContent { Seven7PlayTheme { AboutContent(onBack = {}, onCheckForUpdates = {}) } }
        compose.onRoot().captureRoboImage("build/screenshots/14_about.png")
    }

    @Test
    fun audioInfo() {
        compose.setContent { Seven7PlayTheme { AudioInfoContent(track = sampleTracks.first(), onBack = {}) } }
        compose.onRoot().captureRoboImage("build/screenshots/09_audio_info.png")
    }

    @Test
    fun sleepTimer() {
        compose.setContent {
            Seven7PlayTheme {
                SleepTimerContent(remainingMs = 0, label = null, onBack = {}, onStart = {}, onEndOfTrack = {}, onCancel = {})
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/12_sleep_timer.png")
    }

    @Test
    fun playlists() {
        compose.setContent {
            Seven7PlayTheme {
                PlaylistsContent(
                    playlists = listOf(
                        PlaylistEntity(1, "My Favorites"),
                        PlaylistEntity(2, "Chill Vibes"),
                        PlaylistEntity(3, "Workout"),
                        PlaylistEntity(4, "Road Trip"),
                        PlaylistEntity(5, "Party Hits"),
                        PlaylistEntity(6, "Relaxing"),
                    ),
                    onCreate = {}, onOpen = {}, onDelete = {}, onMore = {}, onFavorites = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/06_playlists.png")
    }

    @Test
    fun library() {
        compose.setContent {
            Seven7PlayTheme {
                LibraryContent(
                    state = LibraryUiState(tracks = sampleTracks),
                    favoriteIds = listOf(1L),
                    onSort = {}, onPlay = {}, onMenu = {}, onPlayNext = {}, onAddToQueue = {},
                    onToggleFavorite = {}, onPlaylists = {}, onAlbum = {}, onArtist = {}, onGenre = {}, onFolder = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/library.png")
    }

    @Test
    fun queue() {
        compose.setContent {
            Seven7PlayTheme {
                QueueContent(
                    queue = sampleTracks,
                    current = sampleTracks.first(),
                    player = PlayerUiState(trackId = 1, isPlaying = true, positionMs = 102_000, durationMs = 204_000),
                    onBack = {}, onMore = {}, onClear = {}, onPlayIndex = {}, onRemove = {}, onMove = { _, _ -> },
                    onOpenPlayer = {}, onToggle = {}, onSave = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/11_queue.png")
    }

    @Test
    fun splash() {
        compose.setContent { Seven7PlayTheme { SplashScreen(onDone = {}) } }
        compose.onRoot().captureRoboImage("build/screenshots/01_splash.png")
    }
}
