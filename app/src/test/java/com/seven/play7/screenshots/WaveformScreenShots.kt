package com.seven.play7.screenshots

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.seven.play7.data.Track
import com.seven.play7.playback.PlayerUiState
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.screens.NowPlayingContent
import com.seven.play7.data.AppSettings
import com.seven.play7.ui.screens.PlaybackSheet
import com.seven.play7.ui.screens.SettingsContent
import com.seven.play7.ui.screens.MoreContent
import com.seven.play7.ui.screens.AudioSettingsContent
import com.seven.play7.ui.theme.AuroraThemeName
import com.seven.play7.ui.theme.Seven7PlayTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs
import kotlin.math.sin

/**
 * The waveform seek bar, the crossfade control and the beat, for him to see before they go in
 * a build.
 *
 * The waveform here is a stand-in with the shape a real song has: a quiet opening, a loud body
 * with a break in it. On the phone the bar draws the file's own decoded shape; the decode itself
 * cannot run in this test, which is exactly why the bar falls back to a flat line when it has
 * nothing, and why that case is drawn as well.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class WaveformScreenShots {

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

    private val levels = floatArrayOf(0.55f, 0.92f, 0.70f, 0.38f, 0.62f)

    /** A song-shaped waveform: quiet opening, loud body, one break. */
    private fun songShape(buckets: Int = 96): FloatArray = FloatArray(buckets) { i ->
        val t = i.toFloat() / buckets
        val opening = (t / 0.07f).coerceIn(0f, 1f)
        val body = 0.55f + 0.45f * abs(sin(t * 21f))
        val breakHere = if (t > 0.46f && t < 0.58f) 0.32f else 1f
        (0.14f + 0.86f * opening * body * breakHere).coerceIn(0f, 1f)
    }

    private fun shoot(name: String, content: @Composable () -> Unit) {
        compose.setContent {
            Seven7PlayTheme(theme = AuroraThemeName.DARK_NEON) { content() }
        }
        compose.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    private fun nowPlaying(waveform: FloatArray?, beat: Float = 0.35f): @Composable () -> Unit = {
        NowPlayingContent(
            player = player,
            track = track,
            onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
            onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
            waveLevels = levels,
            beat = beat,
            waveform = waveform,
            lyricLine = "Pain, you made me a, you made me a believer",
            nextLyricLine = "Second things second, don't you tell me what you think that I could be",
        )
    }

    /** The bar with the track's shape in it, part played, part not. */
    @Test
    fun nowPlayingWaveform() = shoot("31_now_playing_waveform", nowPlaying(songShape()))

    /** No waveform yet, or a file that would not decode: the flat bar, as it is today. */
    @Test
    fun nowPlayingWaveformMissing() = shoot("32_now_playing_waveform_flat", nowPlaying(null))

    /** Right to left: the song runs from the right edge, the way the text does. */
    @Test
    fun nowPlayingWaveformRtl() = shoot("33_now_playing_waveform_rtl") {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            nowPlaying(songShape()).invoke()
        }
    }

    /** A narrow phone: fewer bars rather than a smear. */
    @Test
    @Config(qualifiers = "w320dp-h915dp-xhdpi")
    fun nowPlayingWaveformNarrow() = shoot("34_now_playing_waveform_narrow", nowPlaying(songShape()))

    /** The visualiser on the beat, with the reflection under it. */
    @Test
    fun nowPlayingBeat() = shoot("35_now_playing_beat", nowPlaying(songShape(), beat = 1f))

    /** The expanded visualiser, so the reflection is seen at full size too. */
    @Test
    fun visualiserExpandedWithReflection() {
        compose.setContent {
            Seven7PlayTheme(theme = AuroraThemeName.DARK_NEON) { nowPlaying(songShape()).invoke() }
        }
        compose.onNodeWithTag("visualiser").performClick()
        compose.onRoot().captureRoboImage("build/screenshots/36_visualiser_reflection.png")
    }

    /**
     * What Playback opens on a fresh install: speed as it was, and the crossfade under it with
     * Off selected. This is the state he will actually find, so this is the frame that has to
     * show it; turning the crossfade on is his choice, not something a build does for him.
     */
    @Test
    fun playbackCrossfadeOff() = shoot("37_playback_crossfade_off") {
        AuroraBackground {
            Box(Modifier.fillMaxSize().padding(20.dp)) {
                PlaybackSheet(
                    speed = 1f,
                    crossfadeSeconds = 0,
                    onSpeed = {},
                    onCrossfade = {},
                )
            }
        }
    }

    /** The same panel with a length chosen, so the selected state is visible too. */
    @Test
    fun playbackCrossfadeOn() = shoot("38_playback_crossfade_on") {
        AuroraBackground {
            Box(Modifier.fillMaxSize().padding(20.dp)) {
                PlaybackSheet(
                    speed = 1f,
                    crossfadeSeconds = 6,
                    onSpeed = {},
                    onCrossfade = {},
                )
            }
        }
    }

    /**
     * The theme he actually runs. Everything in this batch that takes its colours from the theme
     * is rendered here in the light one, because a frame in the dark theme said nothing about
     * white text on a white card and he found it on his phone.
     */
    private fun shootLight(name: String, content: @Composable () -> Unit) {
        compose.setContent {
            Seven7PlayTheme(theme = AuroraThemeName.AURORA) { content() }
        }
        compose.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    @Test
    fun playbackCrossfadeLight() = shootLight("39_playback_crossfade_light") {
        AuroraBackground {
            Box(Modifier.fillMaxSize().padding(20.dp)) {
                PlaybackSheet(
                    speed = 1f,
                    crossfadeSeconds = 0,
                    onSpeed = {},
                    onCrossfade = {},
                )
            }
        }
    }

    @Test
    fun settingsLight() = shootLight("40_settings_light") {
        SettingsContent(
            settings = AppSettings(),
            versionName = com.seven.play7.BuildConfig.VERSION_NAME,
            onBack = {}, onSearch = {}, onAppearance = {}, onPlayback = {},
            onAudio = {}, onPermissions = {}, onSleepTimer = {},
            onAbout = {}, onGapless = {}, onIgnoreShortClips = {},
        )
    }

    /**
     * The playing screen in the light theme. It stays the dark stage by design, and the bar and
     * the wave have to be legible on it in this theme too.
     */
    @Test
    fun nowPlayingLight() = shootLight("41_now_playing_light", nowPlaying(songShape()))

    /**
     * The split he decided: More is a hub for places to go, Settings is where things are set.
     * Both are drawn in the light theme, which is the one he runs.
     */
    @Test
    fun moreAfterSplitLight() = shootLight("42_more_light") {
        MoreContent(onQueue = {}, onFolders = {}, onLibrary = {}, onSettings = {})
    }

    @Test
    fun audioConfigurationLight() = shootLight("43_audio_settings_light") {
        AudioSettingsContent(onBack = {}, onEqualizer = {}, onEffects = {})
    }
}
