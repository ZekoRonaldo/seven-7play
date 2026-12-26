package com.seven.play7.screenshots

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.seven.play7.data.Track
import com.seven.play7.playback.PlayerUiState
import com.seven.play7.playback.SleepTimerMode
import com.seven.play7.playback.SleepTimerState
import com.seven.play7.ui.components.WaveLandscape
import com.seven.play7.ui.components.WaveStyle
import com.seven.play7.ui.screens.NowPlayingContent
import com.seven.play7.ui.screens.WaveStyleSheet
import com.seven.play7.ui.theme.AuroraThemeName
import com.seven.play7.ui.theme.Seven7PlayTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The visualiser, for him to see before it goes in a build.
 *
 * The two Now Playing frames use the same content with different band levels: one with the
 * levels at rest, one mid-song, so the difference between "idle" and "following the music"
 * is visible as two pictures rather than claimed in words. The levels here stand in for what
 * the audio tap publishes on the phone; the tap itself runs in the playback pipeline.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class WaveScreenShots {

    @get:Rule
    val compose = createComposeRule()

    private val track = Track(
        1, "Believer", "Imagine Dragons", "Evolve", 11, 204_000L,
        Uri.parse("content://media/external/audio/media/1"),
        "/storage/emulated/0/Music/Believer.mp3", "/storage/emulated/0/Music",
        1, 2017, "audio/mpeg", 320_000, 44_100, 8_500_000L, "Rock",
    )

    private val player = PlayerUiState(
        connected = true, trackId = 1, title = track.title, artist = track.artist,
        isPlaying = true, positionMs = 96_000, durationMs = 204_000,
    )

    private val rest = floatArrayOf(0f, 0f, 0f, 0f, 0f)
    private val midSong = floatArrayOf(0.55f, 0.92f, 0.70f, 0.38f, 0.62f)

    private fun shoot(name: String, content: @Composable () -> Unit) {
        compose.setContent {
            Seven7PlayTheme(theme = AuroraThemeName.DARK_NEON) { content() }
        }
        compose.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    @Test
    fun nowPlayingWaveAtRest() = shoot("22_now_playing_wave_rest") {
        NowPlayingContent(
            player = player.copy(isPlaying = false),
            track = track,
            onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
            onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
            waveLevels = rest,
            lyricLine = "Second things second, don't you tell me what you think that I could be",
            nextLyricLine = "I'm the one at the sail, I'm the master of my sea",
        )
    }

    @Test
    fun nowPlayingWaveMidSong() = shoot("23_now_playing_wave_mid_song") {
        NowPlayingContent(
            player = player,
            track = track,
            onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
            onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
            waveLevels = midSong,
            lyricLine = "I'm the one at the sail, I'm the master of my sea",
            nextLyricLine = "Pain, you made me a, you made me a believer",
        )
    }

    @Test
    fun visualiserStylesSheet() = shoot("24_wave_styles_sheet") {
        // The sheet as it appears on Now Playing, over the screen dimmed behind it, so the
        // picture shows the real thing rather than a panel floating on an empty background.
        Box(Modifier.fillMaxSize()) {
            NowPlayingContent(
                player = player,
                track = track,
                onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
                onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
                waveLevels = midSong,
                lyricLine = "I'm the one at the sail, I'm the master of my sea",
                nextLyricLine = "Pain, you made me a, you made me a believer",
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)))
            WaveStyleSheet(
                selected = 0,
                levels = midSong,
                onSelect = {},
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }

    // The timer button in the control row, with its quick picker open, and a countdown on the
    // button itself so the row shows a timer is running.
    @Test
    fun nowPlayingSleepPicker() {
        compose.setContent {
            Seven7PlayTheme(theme = AuroraThemeName.DARK_NEON) {
                NowPlayingContent(
                    player = player,
                    track = track,
                    onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
                    onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
                    waveLevels = midSong,
                    lyricLine = "I'm the one at the sail, I'm the master of my sea",
                    nextLyricLine = "Pain, you made me a, you made me a believer",
                    sleep = SleepTimerState(SleepTimerMode.COUNTDOWN, 30 * 60_000L, 1_512_000L),
                )
            }
        }
        compose.onNodeWithTag("sleep_timer_button").performClick()
        compose.onRoot().captureRoboImage("build/screenshots/26_now_playing_sleep_picker.png")
    }

    // The same sheet with a typed length: the Custom row and the naming Start button that the
    // Sleep Timer screen has, in the quick sheet behind the moon.
    @Test
    fun nowPlayingSleepPickerCustom() {
        compose.setContent {
            Seven7PlayTheme(theme = AuroraThemeName.DARK_NEON) {
                NowPlayingContent(
                    player = player,
                    track = track,
                    onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
                    onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
                    waveLevels = midSong,
                )
            }
        }
        compose.onNodeWithTag("sleep_timer_button").performClick()
        compose.onNodeWithTag("sleep_custom_field").performTextInput("3")
        compose.onRoot().captureRoboImage("build/screenshots/26b_now_playing_sleep_picker_custom.png")
    }

    // Tapping the wave fills the screen with it.
    @Test
    fun visualiserExpanded() {
        compose.setContent {
            Seven7PlayTheme(theme = AuroraThemeName.DARK_NEON) {
                NowPlayingContent(
                    player = player,
                    track = track,
                    onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
                    onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
                    waveLevels = midSong,
                    lyricLine = "I'm the one at the sail, I'm the master of my sea",
                    nextLyricLine = "Pain, you made me a, you made me a believer",
                )
            }
        }
        compose.onNodeWithTag("visualiser").performClick()
        compose.onRoot().captureRoboImage("build/screenshots/27_visualiser_expanded.png")
    }

    // The same expanded wave with the lyric switch off: wave only, as the switch promises.
    @Test
    fun visualiserExpandedWithoutLyrics() {
        compose.setContent {
            Seven7PlayTheme(theme = AuroraThemeName.DARK_NEON) {
                NowPlayingContent(
                    player = player,
                    track = track,
                    onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
                    onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
                    waveLevels = midSong,
                    lyricLine = null,
                    nextLyricLine = null,
                )
            }
        }
        compose.onNodeWithTag("visualiser").performClick()
        compose.onRoot().captureRoboImage("build/screenshots/28_visualiser_expanded_no_lyric.png")
    }
}
