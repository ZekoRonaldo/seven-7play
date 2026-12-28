package com.seven.play7.screenshots

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.seven.play7.data.AppSettings
import com.seven.play7.playback.PlayerUiState
import com.seven.play7.ui.components.LiveBackground
import com.seven.play7.ui.screens.AppearanceContent
import com.seven.play7.ui.screens.NowPlayingContent
import com.seven.play7.ui.theme.Seven7PlayTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The Live background picker as he reaches it: tap the row in Appearance and the sheet
 * comes up over that screen. The row and the sheet are new surfaces, so both get a frame.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class LiveBackgroundScreenShots {

    /** One track with a cover, so the card has something to draw inside it. */
    private val trackWithArt = com.seven.play7.data.Track(
        1, "Believer", "Imagine Dragons", "Evolve", 11, 204_000,
        android.net.Uri.parse("content://media/external/audio/media/1"),
        "/storage/emulated/0/Music/Believer.mp3", "/storage/emulated/0/Music", 1, 2017,
        "audio/mpeg", 320_000, 44_100, 8_500_000, "Rock",
    )

    @get:Rule
    val compose = createComposeRule()

    private fun appearance(settings: AppSettings = AppSettings()) {
        compose.setContent {
            Seven7PlayTheme {
                AppearanceContent(
                    settings = settings,
                    tab = 0,
                    onTabChange = {}, onBack = {}, onTheme = {}, onAccent = {},
                    onBlur = {}, onDynamicColor = {}, onShowAlbumArt = {},
                    onWaveStyle = {}, onLyricLine = {},
                    onRoundedCorners = {}, onFontScale = {},
                )
            }
        }
    }

    @Test
    fun appearanceShowsTheChoice() {
        appearance(AppSettings(liveBackground = "eagle"))
        compose.onRoot().captureRoboImage("build/screenshots/26_appearance_live_background_row.png")
    }

    @Test
    fun liveBackgroundSheet() {
        appearance(AppSettings(liveBackground = "eagle"))
        compose.onNodeWithText("Live background").performClick()
        compose.onRoot().captureRoboImage("build/screenshots/27_live_background_sheet.png")
    }

    /**
     * The cover as a card over the background. The clip itself cannot appear in a render, so
     * these two frames are about layout only: where the card sits, how much room it leaves
     * around itself, and that the title, waveform and controls have not moved. The moving
     * picture has to be judged on a device.
     */
    @Test
    fun nowPlayingWithTheCard() {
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
                    track = trackWithArt,
                    liveBackground = LiveBackground.Eagle,
                    onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
                    onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/44_now_playing_background_card.png")
    }

    /** The case nobody has seen: a background on, and a track with no art at all. */
    @Test
    fun nowPlayingWithTheCardAndNoArt() {
        compose.setContent {
            Seven7PlayTheme {
                NowPlayingContent(
                    player = PlayerUiState(
                        connected = true,
                        trackId = 1,
                        title = "The Search (Slowed Reverb)",
                        artist = "NF",
                        isPlaying = true,
                        positionMs = 40_000,
                        durationMs = 230_000,
                    ),
                    track = null,
                    liveBackground = LiveBackground.Eagle,
                    onCollapse = {}, onQueue = {}, onLyrics = {}, onInfo = {}, onEqualizer = {},
                    onToggle = {}, onNext = {}, onPrevious = {}, onSeek = {}, onShuffle = {}, onRepeat = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/45_now_playing_background_card_no_art.png")
    }
}
