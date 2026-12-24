package com.seven.play7

import android.net.Uri
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.room.Room
import com.seven.play7.data.Track
import com.seven.play7.data.db.PlaylistEntity
import com.seven.play7.data.db.SevenDatabase
import com.seven.play7.ui.screens.TrackList
import com.seven.play7.ui.theme.Seven7PlayTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Zeko hit this on the phone: playing from a playlist crashed with
 * "Key \"914\" was already used". The list was keyed by the song's id, so a song
 * that sits in the playlist twice produced two identical keys. A playlist row's
 * identity is its position, not the song.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class PlaylistDuplicateTrackTest {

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

    @Test
    fun theSameSongTwiceInAListDoesNotCrashTheList() {
        val twice = listOf(track(914), track(914))
        compose.setContent {
            Seven7PlayTheme {
                TrackList(tracks = twice, onPlay = {})
            }
        }
        compose.onAllNodesWithText("Believer").fetchSemanticsNodes().let { nodes ->
            assertEquals("both rows should be on screen", 2, nodes.size)
        }
    }

    @Test
    fun aPlaylistCanHoldTheSameSongTwiceAndRemoveOneCopy() = runTest {
        val db = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            SevenDatabase::class.java,
        ).allowMainThreadQueries().build()
        try {
            val dao = db.playlistDao()
            val id = dao.insert(PlaylistEntity(name = "On repeat"))
            dao.addTrack(id, 914)
            dao.addTrack(id, 914)

            val entries = dao.observeEntries(id).first()
            assertEquals(listOf(0, 1), entries.map { it.position })
            assertEquals(2, dao.observeCount(id).first())

            dao.deleteEntry(id, entries.first().position)
            assertEquals(listOf(1), dao.observeEntries(id).first().map { it.position })
            assertEquals(1, dao.observeCount(id).first())
        } finally {
            db.close()
        }
    }
}
