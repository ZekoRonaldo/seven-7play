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
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.seven.play7.data.Track
import com.seven.play7.playback.PlayerUiState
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
    private val midSong = floatArrayOf(0.62f, 0.86f, 0.71f, 0.48f, 0.55f)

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
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF171A34), Color(0xFF1D2D70)))
            )
        ) {
            WaveLandscape(
                colors = listOf(Color(0xFF3FB6FF), Color(0xFF8C71FC), Color(0xFFFF7BD1), Color(0xFFFF8A4C)),
                modifier = Modifier.align(Alignment.BottomCenter),
                height = 320.dp,
                levels = midSong,
            )
            WaveStyleSheet(
                selected = 0,
                levels = midSong,
                onSelect = {},
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}
