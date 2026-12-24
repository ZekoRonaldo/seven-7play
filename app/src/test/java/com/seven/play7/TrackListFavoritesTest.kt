package com.seven.play7

import android.net.Uri
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.seven.play7.data.Track
import com.seven.play7.ui.screens.TrackListContent
import com.seven.play7.ui.theme.Seven7PlayTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The track menu offers "Add to favorites" on every list, but only the Library
 * screen passed the callback, so on a playlist, in search, in a folder, in
 * Favorites itself, tapping it did nothing at all: a control that is on screen
 * and does not work. These fail if the list stops carrying the favourite state
 * and the action through.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class TrackListFavoritesTest {

    @get:Rule
    val compose = createComposeRule()

    private fun track(id: Long) = Track(
        id = id,
        title = "Believer",
        artist = "Imagine Dragons",
        album = "Evolve",
        albumId = 1,
        durationMs = 204_000,
        uri = Uri.parse("content://media/external/audio/media/$id"),
        path = "/Music/Believer.mp3",
        folder = "/Music",
        trackNumber = 1,
        year = 2017,
        mimeType = "audio/mpeg",
        bitrate = 320_000,
        sampleRate = 44_100,
        sizeBytes = 8_500_000,
        genre = "Rock",
    )

    /** The generic list screen: folders, albums, artists, genres, favourites. */
    @Test
    fun theListScreenFavouritesTheSong() {
        var toggled: Track? = null
        compose.setContent {
            Seven7PlayTheme {
                TrackListContent(
                    title = "Favorites",
                    tracks = listOf(track(914)),
                    onBack = {},
                    onPlay = {},
                    onMenu = {},
                    favoriteIds = emptyList(),
                    onToggleFavorite = { toggled = it },
                )
            }
        }

        compose.onNodeWithContentDescription("More options").performClick()
        compose.onNodeWithText("Add to favorites").performClick()

        assertTrue("the row's favourite action did nothing", toggled?.id == 914L)
    }

    @Test
    fun anAlreadyFavouriteSongOffersToRemoveIt() {
        compose.setContent {
            Seven7PlayTheme {
                TrackListContent(
                    title = "Favorites",
                    tracks = listOf(track(914)),
                    onBack = {},
                    onPlay = {},
                    onMenu = {},
                    favoriteIds = listOf(914L),
                    onToggleFavorite = {},
                )
            }
        }

        compose.onNodeWithContentDescription("More options").performClick()
        compose.onNodeWithText("Remove from favorites").assertExists()
    }
}
