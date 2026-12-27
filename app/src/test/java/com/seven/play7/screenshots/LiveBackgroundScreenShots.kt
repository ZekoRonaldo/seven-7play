package com.seven.play7.screenshots

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.seven.play7.data.AppSettings
import com.seven.play7.ui.screens.AppearanceContent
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
}
