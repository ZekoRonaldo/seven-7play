package com.seven.play7.screenshots

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import com.seven.play7.data.Track
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraBottomNav
import com.seven.play7.ui.components.NavTab
import com.seven.play7.ui.screens.HomeContent
import com.seven.play7.ui.theme.Seven7PlayTheme
import com.seven.play7.ui.viewmodel.LibraryUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Home at the sizes a phone actually uses: a normal width at the normal font size,
 * then the same width with the system font turned up. The 320dp/1.5x frames caught
 * the narrow case but never showed what a normal phone looks like, which is where a
 * text-size change is felt first.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class NormalWidthHomeScreenShots {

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
    // ends in Arabic is the case that ran under the duration on the right.
    private val mixedTracks = listOf(
        track(11, "Habibi \u062D\u0628\u064A\u0628\u064A", "Amr Diab", "Tamally Maak"),
        track(12, "Ya Lail \u064A\u0627 \u0644\u064A\u0644 \u064A\u0627 \u0644\u064A\u0644", "Sherine", "Sabri Aalil"),
        track(13, "\u062D\u0628\u064A\u0628\u064A \u064A\u0627 \u0646\u0648\u0631 \u0627\u0644\u0639\u064A\u0646", "Wael Kfoury", "Albi"),
        // Long enough to reach the duration column, which is the case that failed.
        track(14, "Ya Lail Ya Lail Ya Lail \u064A\u0627 \u0644\u064A\u0644 \u064A\u0627 \u0644\u064A\u0644 \u064A\u0627 \u0644\u064A\u0644", "Sherine", "Sabri Aalil"),
        track(15, "This Is A Very Long Latin Title That Should End In An Ellipsis", "Someone", "Album"),
        track(16, "\u0623\u063A\u0646\u064A\u0629 \u0637\u0648\u064A\u0644\u0629 \u062C\u062F\u0627 \u0644\u0644\u063A\u0627\u064A\u0629 \u0648\u0627\u0644\u0639\u0646\u0648\u0627\u0646 \u0645\u062E\u062A\u0644\u0641", "Fairuz", "Album"),
    )

    private fun shoot(name: String, fontScale: Float = 1f, tracks: List<Track> = sampleTracks) {
        compose.setContent {
            val base = LocalDensity.current
            Seven7PlayTheme(theme = com.seven.play7.ui.theme.AuroraThemeName.DARK_NEON) {
                CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale)) {
                    AuroraBackground {
                        Column(Modifier.fillMaxSize()) {
                            Box(Modifier.weight(1f)) {
                                HomeContent(
                                    state = LibraryUiState(tracks = tracks),
                                    recent = tracks,
                                    onMenu = {}, onSearch = {}, onSettings = {}, onLibrary = {},
                                    onFolders = {}, onScan = {}, onPlayTrack = {},
                                )
                            }
                            AuroraBottomNav(selected = NavTab.HOME, onSelect = {})
                        }
                    }
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
    fun home411NormalFont() = shoot("nw_home_411_100")

    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
    fun home360NormalFont() = shoot("nw_home_360_100")

    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
    fun home360LargeFont() = shoot("nw_home_360_125", fontScale = 1.25f)

    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
    fun home360LargestFont() = shoot("nw_home_360_150", fontScale = 1.5f)

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
    fun homeMixedTitles411() = shoot("nw_home_arabic_411", tracks = mixedTracks)

    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
    fun homeMixedTitles360() = shoot("nw_home_arabic_360", tracks = mixedTracks)

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
    fun miniPlayerMixedTitle() {
        compose.setContent {
            Seven7PlayTheme(theme = com.seven.play7.ui.theme.AuroraThemeName.DARK_NEON) {
                AuroraBackground {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f))
                        com.seven.play7.ui.components.MiniPlayer(
                            title = mixedTracks[3].title,
                            artist = mixedTracks[3].artist,
                            artwork = null,
                            isPlaying = true,
                            progress = 0.4f,
                            onToggle = {},
                            onClick = {},
                        )
                        AuroraBottomNav(selected = NavTab.HOME, onSelect = {})
                    }
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/nw_mini_arabic_411.png")
    }
}
