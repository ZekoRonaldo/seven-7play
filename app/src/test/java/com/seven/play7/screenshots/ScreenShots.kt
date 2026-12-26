package com.seven.play7.screenshots

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.seven.play7.data.AppSettings
import com.seven.play7.data.Folder
import com.seven.play7.data.LyricLine
import com.seven.play7.data.Lyrics
import com.seven.play7.data.Track
import com.seven.play7.data.db.PlaylistWithCount
import com.seven.play7.playback.EffectsController
import com.seven.play7.playback.PlayerUiState
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.screens.AboutContent
import com.seven.play7.ui.screens.AppearanceContent
import com.seven.play7.ui.screens.AudioEffectsContent
import com.seven.play7.ui.screens.AudioInfoContent
import com.seven.play7.ui.screens.EqualizerContent
import com.seven.play7.ui.screens.FoldersContent
import com.seven.play7.ui.screens.HomeContent
import com.seven.play7.ui.screens.LibraryContent
import com.seven.play7.ui.screens.LyricsContent
import com.seven.play7.ui.screens.MoreContent
import com.seven.play7.ui.screens.NowPlayingContent
import com.seven.play7.ui.screens.PlaylistsContent
import com.seven.play7.ui.screens.QueueContent
import com.seven.play7.ui.screens.SearchContent
import com.seven.play7.ui.screens.SettingsContent
import com.seven.play7.ui.screens.SleepTimerContent
import com.seven.play7.ui.screens.SplashScreen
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
                SleepTimerContent(onBack = {}, onStart = {}, onEndOfTrack = {}, onCancel = {})
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/12_sleep_timer.png")
    }

    // The same screen with a typed length, so the frame shows the field in use: three
    // seconds, which is the shortest the timer takes.
    @Test
    fun sleepTimerCustomLength() {
        compose.setContent {
            Seven7PlayTheme {
                SleepTimerContent(
                    initialCustomText = "3",
                    onBack = {}, onStart = {}, onEndOfTrack = {}, onCancel = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/12b_sleep_timer_custom.png")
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
                    onWaveStyle = {}, onLyricLine = {},
                    onRoundedCorners = {}, onFontScale = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/08_appearance.png")
    }

    // The style sheet as he reaches it: tap Visualiser in Appearance, and the sheet comes up
    // over that screen. This one taps the row for real rather than composing the sheet beside
    // the screen, so the picture shows the route he will use.
    @Test
    fun appearanceVisualiserSheet() {
        compose.setContent {
            Seven7PlayTheme {
                AppearanceContent(
                    settings = AppSettings(),
                    tab = 0,
                    onTabChange = {}, onBack = {}, onTheme = {}, onAccent = {},
                    onBlur = {}, onDynamicColor = {}, onShowAlbumArt = {},
                    onWaveStyle = {}, onLyricLine = {},
                    onRoundedCorners = {}, onFontScale = {},
                )
            }
        }
        compose.onNodeWithText("Visualiser").performClick()
        compose.onRoot().captureRoboImage("build/screenshots/25_appearance_visualiser.png")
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
 * The colourised icon set: one board with every icon large enough to judge the
 * shapes on their own, then the same four screens he has been looking at with the
 * set in place. Dark throughout, because that is the theme the app runs in.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class SevenIconSetScreenShots {

    @get:Rule
    val compose = createComposeRule()

    private val sampleTracks = listOf(
        Track(1, "Believer", "Imagine Dragons", "Evolve", 11, 204_000, Uri.parse("content://media/external/audio/media/1"), "/storage/emulated/0/Music/Believer.mp3", "/storage/emulated/0/Music", 1, 2017, "audio/mpeg", 320_000, 44_100, 8_500_000, "Rock"),
        Track(2, "Starboy", "The Weeknd", "Starboy", 12, 230_000, Uri.parse("content://media/external/audio/media/2"), "/storage/emulated/0/Music/Starboy.mp3", "/storage/emulated/0/Music", 2, 2016, "audio/mpeg", 320_000, 44_100, 9_100_000, "R&B"),
        Track(3, "Fix You", "Coldplay", "X&Y", 13, 295_000, Uri.parse("content://media/external/audio/media/3"), "/storage/emulated/0/Music/Fix You.mp3", "/storage/emulated/0/Music", 3, 2005, "audio/mpeg", 320_000, 44_100, 11_200_000, "Rock"),
    )

    private fun shoot(screen: String, content: @Composable () -> Unit) {
        compose.setContent {
            Seven7PlayTheme(theme = com.seven.play7.ui.theme.AuroraThemeName.DARK_NEON) {
                AuroraBackground { content() }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/sevenicons_$screen.png")
    }

    // The Genres burst on its own, at tile size and large, so the silhouette can be judged
    // against the crop without a screen around it. Genres has no surface of its own since
    // Playlists took the Quick Access tile back, so this is where the glyph is proved.
    @Test
    fun genresGlyph() = shoot("genres") {
        val c = com.seven.play7.ui.theme.AuroraTheme.colors
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            androidx.compose.material3.Text(
                "Genres glyph",
                color = c.textPrimary,
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            )
            androidx.compose.foundation.layout.Box(Modifier.height(24.dp))
            com.seven.play7.ui.theme.SevenIconTile(icon = com.seven.play7.ui.theme.SevenIcons.Genres, size = 160.dp)
            androidx.compose.foundation.layout.Box(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                com.seven.play7.ui.theme.SevenIconTile(icon = com.seven.play7.ui.theme.SevenIcons.Genres, size = 64.dp)
                com.seven.play7.ui.theme.SevenIconTile(icon = com.seven.play7.ui.theme.SevenIcons.Genres, size = 40.dp)
                com.seven.play7.ui.theme.SevenIconTile(icon = com.seven.play7.ui.theme.SevenIcons.Genres, size = 28.dp)
            }
            androidx.compose.foundation.layout.Box(Modifier.height(24.dp))
            // The path itself, in plain ink, so the lobes are not read through a tile.
            androidx.compose.material3.Icon(
                com.seven.play7.ui.theme.SevenIcons.Genres.glyph,
                contentDescription = null,
                tint = c.textPrimary,
                modifier = Modifier.size(200.dp),
            )
        }
    }

    @Composable
    private fun iconBoard() {
        val c = com.seven.play7.ui.theme.AuroraTheme.colors
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 20.dp)) {
            androidx.compose.material3.Text(
                "Icon set",
                color = c.textPrimary,
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            )
            androidx.compose.material3.Text(
                "Each icon is its own illustration. One overlay makes them a set.",
                color = c.textSecondary,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            )
            androidx.compose.foundation.layout.Box(Modifier.height(10.dp))
            com.seven.play7.ui.theme.SevenIcons.all.chunked(4).forEach { row ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { icon ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            com.seven.play7.ui.theme.SevenIconTile(icon = icon, size = 64.dp)
                            androidx.compose.foundation.layout.Box(Modifier.height(7.dp))
                            androidx.compose.material3.Text(
                                icon.name,
                                color = c.textPrimary,
                                style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    repeat(4 - row.size) { androidx.compose.foundation.layout.Box(Modifier.weight(1f)) }
                }
            }
        }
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
            androidx.compose.foundation.layout.Box(Modifier.weight(1f)) {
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
        // The nav bar is part of the frame: the list itself carries no row icons,
        // so without it this frame would show none of the set.
        Column(Modifier.fillMaxSize()) {
            androidx.compose.foundation.layout.Box(Modifier.weight(1f)) {
                LibraryContent(
                    state = LibraryUiState(tracks = sampleTracks),
                    favoriteIds = listOf(1L),
                    onSort = {}, onPlay = {}, onMenu = {}, onPlayNext = {}, onAddToQueue = {},
                    onToggleFavorite = {}, onPlaylists = {}, onAlbum = {}, onArtist = {}, onGenre = {}, onFolder = {},
                )
            }
            com.seven.play7.ui.components.AuroraBottomNav(
                selected = com.seven.play7.ui.components.NavTab.LIBRARY,
                onSelect = {},
            )
        }
    }

    // The library with three songs chosen: the selection bar and the chosen rows.
    @Test
    fun librarySelection() {
        compose.setContent {
            Seven7PlayTheme {
                LibraryContent(
                    state = LibraryUiState(tracks = sampleTracks),
                    favoriteIds = listOf(1L),
                    initialSelection = setOf(1L, 2L, 3L),
                    onSort = {}, onPlay = {}, onMenu = {}, onPlayNext = {}, onAddToQueue = {},
                    onToggleFavorite = {}, onPlaylists = {}, onAlbum = {}, onArtist = {}, onGenre = {}, onFolder = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/29_library_selection.png")
    }

    // Settings with folders picked and one song removed, so both new rows are visible.
    @Test
    fun settingsFolders() {
        compose.setContent {
            Seven7PlayTheme {
                SettingsContent(
                    settings = AppSettings(
                        scanFolders = setOf("content://com.android.externalstorage.documents/tree/primary%3AMusic"),
                        hiddenTracks = setOf(7L),
                    ),
                    versionName = com.seven.play7.BuildConfig.VERSION_NAME,
                    onBack = {}, onSearch = {}, onAppearance = {}, onPlayback = {},
                    onAudio = {}, onEngine = {}, onPermissions = {}, onSleepTimer = {},
                    onAbout = {}, onGapless = {}, onIgnoreShortClips = {}, onExcludedFolders = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/30_settings_folders.png")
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

    @Test fun iconBoardDark() = shoot("board", { iconBoard() })
    @Test fun iconMoreDark() = shoot("more", more())
    @Test fun iconHomeDark() = shoot("home", home())
    @Test fun iconLibraryDark() = shoot("library", library())
    @Test fun iconSettingsDark() = shoot("settings", settings())

    @Test
    fun iconNavStripDark() {
        compose.setContent {
            Seven7PlayTheme(theme = com.seven.play7.ui.theme.AuroraThemeName.DARK_NEON) {
                AuroraBackground {
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
                        com.seven.play7.ui.components.AuroraBottomNav(
                            selected = com.seven.play7.ui.components.NavTab.HOME,
                            onSelect = {},
                            modifier = Modifier.testTag("sevenNav"),
                        )
                    }
                }
            }
        }
        compose.onNodeWithTag("sevenNav").captureRoboImage("build/screenshots/sevenicons_nav.png")
    }

    /** The nav bar on a small phone: 320dp wide, where four 32dp tiles have to fit. */
    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
    fun iconHomeSmallDark() = shoot("home_small", home())

    /** The same set at 3x density, so a tile that is soft or clipped shows up. */
    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
    fun iconMoreXxDensity() = shoot("more_xxhdpi", more())
}
