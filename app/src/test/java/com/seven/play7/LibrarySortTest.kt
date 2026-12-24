package com.seven.play7

import android.net.Uri
import com.seven.play7.data.SortOrder
import com.seven.play7.data.Track
import com.seven.play7.data.search
import com.seven.play7.data.sortedBy
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Recently added, most played and search, the three the library screen offers. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LibrarySortTest {

    private fun track(id: Long, title: String, artist: String, album: String) = Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        albumId = 1,
        durationMs = 200_000,
        uri = Uri.parse("content://media/external/audio/media/$id"),
        path = "/Music/$title.mp3",
        folder = "/Music",
        trackNumber = id.toInt(),
        year = 2020,
        mimeType = "audio/mpeg",
        bitrate = 320_000,
        sampleRate = 44_100,
        sizeBytes = 1_000_000,
        genre = "Rock",
    )

    private val tracks = listOf(
        track(1, "Believer", "Imagine Dragons", "Evolve"),
        track(2, "Starboy", "The Weeknd", "Starboy"),
        track(3, "Fix You", "Coldplay", "X&Y"),
    )

    @Test
    fun mostPlayedPutsTheMostPlayedFirstAndNeverPlayedLast() {
        val counts = mapOf(1L to 4, 2L to 0, 3L to 9)
        assertEquals(listOf(3L, 1L, 2L), tracks.sortedBy(SortOrder.MOST_PLAYED, counts).map { it.id })
    }

    @Test
    fun recentlyAddedIsNewestFirst() {
        assertEquals(listOf(3L, 2L, 1L), tracks.sortedBy(SortOrder.DATE_ADDED).map { it.id })
    }

    @Test
    fun searchLooksAtTitleArtistAndAlbum() {
        assertEquals(listOf(2L), tracks.search("weeknd").map { it.id })
        assertEquals(listOf(3L), tracks.search("x&y").map { it.id })
        assertEquals(listOf(1L), tracks.search("believer").map { it.id })
        assertEquals(3, tracks.search("").size)
    }
}
