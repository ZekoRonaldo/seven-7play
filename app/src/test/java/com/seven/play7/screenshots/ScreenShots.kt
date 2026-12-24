package com.seven.play7.screenshots

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.seven.play7.data.Track
import com.seven.play7.playback.PlayerUiState
import com.seven.play7.ui.screens.AboutContent
import com.seven.play7.ui.screens.AudioInfoContent
import com.seven.play7.ui.screens.HomeContent
import com.seven.play7.data.AppSettings
import com.seven.play7.data.Folder
import com.seven.play7.data.LyricLine
import com.seven.play7.data.Lyrics
import com.seven.play7.data.db.PlaylistWithCount
import com.seven.play7.playback.EffectsController
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.screens.AppearanceContent
import com.seven.play7.ui.screens.AudioEffectsContent
import com.seven.play7.ui.screens.EqualizerContent
import com.seven.play7.ui.screens.FoldersContent
import com.seven.play7.ui.screens.LyricsContent
import com.seven.play7.ui.screens.MoreContent
import com.seven.play7.ui.screens.SearchContent
import com.seven.play7.ui.screens.SettingsContent
import com.seven.play7.ui.screens.TrackListContent
import com.seven.play7.ui.screens.NowPlayingContent
import com.seven.play7.ui.screens.LibraryContent
import com.seven.play7.ui.screens.PlaylistsContent
import com.seven.play7.ui.screens.QueueContent
import com.seven.play7.ui.screens.SleepTimerContent
import com.seven.play7.ui.screens.SplashScreen
import com.seven.play7.ui.theme.Seven7PlayTheme
import com.seven.play7.ui.viewmodel.LibraryUiState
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

    private val sampleTracks = listOf(
        Track(1, "Believer", "Imagine Dragons", "Evolve", 11, 204_000, Uri.parse("content://media/external/audio/media/1"), "/storage/emulated/0/Music/Believer.mp3", "/storage/emulated/0/Music", 1, 2017, "audio/mpeg", 320_000, 44_100, 8_500_000, "Rock"),
        Track(2, "Starboy", "The Weeknd", "Starboy", 12, 230_000, Uri.parse("content://media/external/audio/media/2"), "/storage/emulated/0/Music/Starboy.mp3", "/storage/emulated/0/Music", 2, 2016, "audio/mpeg", 320_000, 44_100, 9_100_000, "R&B"),
        Track(3, "Fix You", "Coldplay", "X&Y", 13, 295_000, Uri.parse("content://media/external/audio/media/3"), "/storage/emulated/0/Music/Fix You.mp3", "/storage/emulated/0/Music", 3, 2005, "audio/mpeg", 320_000, 44_100, 11_200_000, "Rock"),
    )

    @Test
    fun home() {
        compose.setContent {
            Seven7PlayTheme {
              AuroraBackground {
                HomeContent(
                    state = LibraryUiState(tracks = sampleTracks),
                    recent = sampleTracks,
                    onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
                    onFolders = {}, onScan = {}, onPlayTrack = {},
                )
              }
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
              AuroraBackground {
                PlaylistsContent(
                    playlists = listOf(
                        PlaylistWithCount(2, "Chill Vibes", 96),
                        PlaylistWithCount(3, "Workout", 72),
                        PlaylistWithCount(4, "Road Trip", 120),
                        PlaylistWithCount(5, "Party Hits", 180),
                        PlaylistWithCount(6, "Relaxing", 97),
                    ),
                    favoriteCount = 248,
                    onCreate = {}, onOpen = {}, onRename = { _, _ -> }, onDelete = {}, onMore = {}, onFavorites = {},
                )
              }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/06_playlists.png")
    }

    @Test
    fun library() {
        compose.setContent {
            Seven7PlayTheme {
              AuroraBackground {
                LibraryContent(
                    state = LibraryUiState(tracks = sampleTracks),
                    favoriteIds = listOf(1L),
                    onSort = {}, onPlay = {}, onMenu = {}, onPlayNext = {}, onAddToQueue = {},
                    onToggleFavorite = {}, onPlaylists = {}, onAlbum = {}, onArtist = {}, onGenre = {}, onFolder = {},
                )
              }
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

    @Test
    fun settings() {
        compose.setContent {
            Seven7PlayTheme {
                SettingsContent(
                    settings = AppSettings(),
                    versionName = com.seven.play7.BuildConfig.VERSION_NAME,
                    onBack = {}, onSearch = {}, onAppearance = {}, onPlayback = {},
                    onAudio = {}, onEngine = {}, onPermissions = {}, onSleepTimer = {},
                    onAbout = {}, onGapless = {}, onIgnoreShortClips = {}, onExcludedFolders = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/07_settings.png")
    }

    @Test
    fun appearance() {
        compose.setContent {
            Seven7PlayTheme {
                AppearanceContent(
                    settings = AppSettings(),
                    tab = 0,
                    onTabChange = {}, onBack = {}, onTheme = {}, onAccent = {},
                    onBlur = {}, onDynamicColor = {}, onShowAlbumArt = {},
                    onRoundedCorners = {}, onFontScale = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/08_appearance.png")
    }

    @Test
    fun folders() {
        compose.setContent {
            Seven7PlayTheme {
                FoldersContent(
                    folders = listOf(
                        Folder("/storage/emulated/0/Music", "Music", 214),
                        Folder("/storage/emulated/0/Music/Rock", "Rock", 46),
                        Folder("/storage/emulated/0/Music/R&B", "R&B", 38),
                        Folder("/storage/emulated/0/Download", "Download", 22),
                        Folder("/storage/emulated/0/WhatsApp Audio", "WhatsApp Audio", 12),
                    ),
                    onBack = {}, onSearch = {}, onOpen = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/10_folders.png")
    }

    @Test
    fun equalizer() {
        compose.setContent {
            Seven7PlayTheme {
                EqualizerContent(
                    state = EffectsController.State(
                        attached = true,
                        enabled = true,
                        preset = "Rock",
                        bands = listOf(
                            EffectsController.Band(0, 60, -1500, 1500),
                            EffectsController.Band(1, 230, -1500, 1500),
                            EffectsController.Band(2, 910, -1500, 1500),
                            EffectsController.Band(3, 3600, -1500, 1500),
                            EffectsController.Band(4, 14000, -1500, 1500),
                        ),
                        levels = listOf(600, 350, -100, 250, 500),
                        preamp = 2,
                        presets = listOf("Custom", "Flat", "Rock", "Pop", "Jazz"),
                    ),
                    menuOpen = false,
                    onMenuOpen = {}, onBack = {}, onEnabled = {}, onPreset = {},
                    onBand = { _, _ -> }, onPreamp = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/04_equalizer.png")
    }

    @Test
    fun audioEffects() {
        compose.setContent {
            Seven7PlayTheme {
                AudioEffectsContent(
                    state = EffectsController.State(
                        attached = true,
                        enabled = true,
                        preset = "Pop",
                        bassBoost = 400,
                        bassSupported = true,
                        virtualizerSupported = true,
                        virtualizerOn = true,
                        loudnessSupported = true,
                        loudnessOn = false,
                        balance = -0.2f,
                    ),
                    onBack = {}, onEnabled = {}, onBass = {}, onVirtualizer = {},
                    onLoudness = {}, onBalance = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/05_audio_effects.png")
    }

    @Test
    fun lyrics() {
        val track = sampleTracks.first()
        compose.setContent {
            Seven7PlayTheme {
                LyricsContent(
                    track = track,
                    lyrics = Lyrics(
                        lines = listOf(
                            LyricLine(0, "First things first"),
                            LyricLine(4_000, "I'ma say all the words inside my head"),
                            LyricLine(8_000, "I'm fired up and tired of the way"),
                            LyricLine(12_000, "that things have been, oh ooh"),
                            LyricLine(16_000, "The way that things have been, oh ooh"),
                        ),
                        synced = true,
                        source = "lrc",
                    ),
                    positionMs = 9_000,
                    durationMs = 204_000,
                    onBack = {}, onQueue = {}, onShare = {}, onSeek = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/13_lyrics.png")
    }

    @Test
    fun search() {
        compose.setContent {
            Seven7PlayTheme {
                SearchContent(
                    query = "bel",
                    tracks = sampleTracks,
                    onQueryChange = {}, onClear = {}, onPlay = {}, onMenu = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/search.png")
    }

    @Test
    fun more() {
        compose.setContent {
            Seven7PlayTheme {
                MoreContent(
                    onSettings = {}, onQueue = {}, onFolders = {},
                    onEqualizer = {}, onEffects = {}, onSleepTimer = {}, onAppearance = {},
                    onAbout = {}, onLibrary = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/more.png")
    }

    @Test
    fun trackList() {
        compose.setContent {
            Seven7PlayTheme {
                TrackListContent(
                    title = "Favorites",
                    tracks = sampleTracks,
                    onBack = {}, onPlay = {}, onMenu = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/track_list.png")
    }

    // ---- The spec's three device checks: small phone, large system font, RTL ----

    @Test
    @Config(qualifiers = "w320dp-h640dp-hdpi")
    fun homeOnASmallPhone() {
        compose.setContent {
            Seven7PlayTheme {
                AuroraBackground {
                    HomeContent(
                        state = LibraryUiState(tracks = sampleTracks),
                        recent = sampleTracks,
                        onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
                        onFolders = {}, onScan = {}, onPlayTrack = {},
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/checks/home_small_phone.png")
    }

    @Test
    fun homeWithALargeSystemFont() {
        org.robolectric.RuntimeEnvironment.setFontScale(1.5f)
        compose.setContent {
            Seven7PlayTheme(fontScale = 1.5f) {
                AuroraBackground {
                    HomeContent(
                        state = LibraryUiState(tracks = sampleTracks),
                        recent = sampleTracks,
                        onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
                        onFolders = {}, onScan = {}, onPlayTrack = {},
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/checks/home_large_font.png")
    }

    @Test
    @Config(qualifiers = "ar-rEG-ldrtl-w411dp-h915dp-xhdpi")
    fun homeWithArabicSongNamesInRtl() {
        val arabic = listOf(
            Track(91, "\u0623\u063a\u0646\u064a\u0629 \u0627\u0644\u0644\u064a\u0644", "\u0641\u064a\u0631\u0648\u0632", "\u0627\u0644\u0623\u0644\u0628\u0648\u0645", 9, 210_000, Uri.parse("content://media/external/audio/media/91"), "/storage/emulated/0/Music/night.mp3", "/storage/emulated/0/Music", 1, 2019, "audio/mpeg", 320_000, 44_100, 8_000_000, "\u0639\u0631\u0628\u064a"),
        )
        compose.setContent {
            Seven7PlayTheme {
                AuroraBackground {
                    HomeContent(
                        state = LibraryUiState(tracks = arabic),
                        recent = arabic,
                        onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
                        onFolders = {}, onScan = {}, onPlayTrack = {},
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/checks/home_rtl_arabic.png")
    }
}

/**
 * The three icon colour systems, each rendered through the same four real screens
 * so they can be compared like for like. Nothing here is a mockup: these are the
 * app's own Content composables with the palette swapped.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class IconSystemScreenShots {

    @get:Rule
    val compose = createComposeRule()

    private val sampleTracks = listOf(
        Track(1, "Believer", "Imagine Dragons", "Evolve", 11, 204_000, Uri.parse("content://media/external/audio/media/1"), "/storage/emulated/0/Music/Believer.mp3", "/storage/emulated/0/Music", 1, 2017, "audio/mpeg", 320_000, 44_100, 8_500_000, "Rock"),
        Track(2, "Starboy", "The Weeknd", "Starboy", 12, 230_000, Uri.parse("content://media/external/audio/media/2"), "/storage/emulated/0/Music/Starboy.mp3", "/storage/emulated/0/Music", 2, 2016, "audio/mpeg", 320_000, 44_100, 9_100_000, "R&B"),
        Track(3, "Fix You", "Coldplay", "X&Y", 13, 295_000, Uri.parse("content://media/external/audio/media/3"), "/storage/emulated/0/Music/Fix You.mp3", "/storage/emulated/0/Music", 3, 2005, "audio/mpeg", 320_000, 44_100, 11_200_000, "Rock"),
    )

    private fun shoot(
        style: com.seven.play7.ui.theme.IconStyle,
        screen: String,
        content: @Composable () -> Unit,
        theme: com.seven.play7.ui.theme.AuroraThemeName = com.seven.play7.ui.theme.AuroraThemeName.AURORA,
    ) {
        compose.setContent {
            Seven7PlayTheme(theme = theme) {
                androidx.compose.runtime.CompositionLocalProvider(
                    com.seven.play7.ui.theme.LocalIconStyle provides style
                ) {
                    AuroraBackground { content() }
                }
            }
        }
        val name = style.name.lowercase()
        val dark = theme == com.seven.play7.ui.theme.AuroraThemeName.DARK_NEON
        val prefix = if (dark) "icons_dark" else "icons"
        compose.onRoot().captureRoboImage("build/screenshots/${prefix}_${name}_$screen.png")
    }

    private fun more() = @Composable {
        MoreContent(
            onSettings = {}, onQueue = {}, onFolders = {},
            onEqualizer = {}, onEffects = {}, onSleepTimer = {}, onAppearance = {},
            onAbout = {}, onLibrary = {},
        )
    }

    private fun home() = @Composable {
        Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
        HomeContent(
            state = LibraryUiState(tracks = sampleTracks),
            recent = sampleTracks,
            onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
            onFolders = {}, onScan = {}, onPlayTrack = {},
        )
        }
        com.seven.play7.ui.components.AuroraBottomNav(
            selected = com.seven.play7.ui.components.NavTab.HOME,
            onSelect = {},
        )
        }
    }

    private fun library() = @Composable {
        LibraryContent(
            state = LibraryUiState(tracks = sampleTracks),
            favoriteIds = listOf(1L),
            onSort = {}, onPlay = {}, onMenu = {}, onPlayNext = {}, onAddToQueue = {},
            onToggleFavorite = {}, onPlaylists = {}, onAlbum = {}, onArtist = {}, onGenre = {}, onFolder = {},
        )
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

    @Test fun areaMore() = shoot(com.seven.play7.ui.theme.IconStyle.AREA, "more", more())
    @Test fun areaHome() = shoot(com.seven.play7.ui.theme.IconStyle.AREA, "home", home())
    @Test fun areaLibrary() = shoot(com.seven.play7.ui.theme.IconStyle.AREA, "library", library())
    @Test fun areaSettings() = shoot(com.seven.play7.ui.theme.IconStyle.AREA, "settings", settings())

    @Test fun rampMore() = shoot(com.seven.play7.ui.theme.IconStyle.RAMP, "more", more())
    @Test fun rampHome() = shoot(com.seven.play7.ui.theme.IconStyle.RAMP, "home", home())
    @Test fun rampLibrary() = shoot(com.seven.play7.ui.theme.IconStyle.RAMP, "library", library())
    @Test fun rampSettings() = shoot(com.seven.play7.ui.theme.IconStyle.RAMP, "settings", settings())

    @Test fun quietMore() = shoot(com.seven.play7.ui.theme.IconStyle.QUIET, "more", more())
    @Test fun quietHome() = shoot(com.seven.play7.ui.theme.IconStyle.QUIET, "home", home())
    @Test fun quietLibrary() = shoot(com.seven.play7.ui.theme.IconStyle.QUIET, "library", library())
    @Test fun quietSettings() = shoot(com.seven.play7.ui.theme.IconStyle.QUIET, "settings", settings())

    // The app he actually runs: dark. Same four screens, same three systems.
    private val dark = com.seven.play7.ui.theme.AuroraThemeName.DARK_NEON

    @Test fun darkAreaMore() = shoot(com.seven.play7.ui.theme.IconStyle.AREA, "more", more(), dark)
    @Test fun darkAreaHome() = shoot(com.seven.play7.ui.theme.IconStyle.AREA, "home", home(), dark)
    @Test fun darkAreaLibrary() = shoot(com.seven.play7.ui.theme.IconStyle.AREA, "library", library(), dark)
    @Test fun darkAreaSettings() = shoot(com.seven.play7.ui.theme.IconStyle.AREA, "settings", settings(), dark)

    @Test fun darkRampMore() = shoot(com.seven.play7.ui.theme.IconStyle.RAMP, "more", more(), dark)
    @Test fun darkRampHome() = shoot(com.seven.play7.ui.theme.IconStyle.RAMP, "home", home(), dark)
    @Test fun darkRampLibrary() = shoot(com.seven.play7.ui.theme.IconStyle.RAMP, "library", library(), dark)
    @Test fun darkRampSettings() = shoot(com.seven.play7.ui.theme.IconStyle.RAMP, "settings", settings(), dark)

    @Test fun darkQuietMore() = shoot(com.seven.play7.ui.theme.IconStyle.QUIET, "more", more(), dark)
    @Test fun darkQuietHome() = shoot(com.seven.play7.ui.theme.IconStyle.QUIET, "home", home(), dark)
    @Test fun darkQuietLibrary() = shoot(com.seven.play7.ui.theme.IconStyle.QUIET, "library", library(), dark)
    @Test fun darkQuietSettings() = shoot(com.seven.play7.ui.theme.IconStyle.QUIET, "settings", settings(), dark)
}
