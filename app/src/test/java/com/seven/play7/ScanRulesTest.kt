package com.seven.play7

import android.net.Uri
import com.seven.play7.data.MediaLibraryRepository
import com.seven.play7.data.Track
import com.seven.play7.data.filterTracks
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The scanning rules behind the Settings switches, tested without a device. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScanRulesTest {

    private fun track(id: Long, folder: String, durationMs: Long) = Track(
        id = id,
        title = "Track $id",
        artist = "Artist",
        album = "Album",
        albumId = 1,
        durationMs = durationMs,
        uri = Uri.parse("content://media/external/audio/media/$id"),
        path = "$folder/file$id.mp3",
        folder = folder,
        trackNumber = id.toInt(),
        year = 2020,
        mimeType = "audio/mpeg",
        bitrate = 320_000,
        sampleRate = 44_100,
        sizeBytes = 1_000_000,
        genre = "Rock",
    )

    private val tracks = listOf(
        track(1, "/Music", 200_000),
        track(2, "/Music/Ringtones", 5_000),
        track(3, "/Download", 180_000),
        track(4, "/Music", 12_000),
    )

    @Test
    fun shortClipsAreSkippedOnlyWhenTheSettingIsOn() {
        assertEquals(4, tracks.filterTracks(ignoreShortClips = false, ignoredFolders = emptySet()).size)
        val filtered = tracks.filterTracks(ignoreShortClips = true, ignoredFolders = emptySet())
        assertEquals(listOf(1L, 3L), filtered.map { it.id })
        assertEquals(MediaLibraryRepository.MIN_CLIP_MS, 30_000L)
    }

    @Test
    fun anExcludedFolderTakesItsSubfoldersWithIt() {
        val filtered = tracks.filterTracks(ignoreShortClips = false, ignoredFolders = setOf("/Music"))
        assertEquals(listOf(3L), filtered.map { it.id })
    }

    @Test
    fun excludingOneFolderLeavesTheOthersAlone() {
        val filtered = tracks.filterTracks(ignoreShortClips = false, ignoredFolders = setOf("/Download"))
        assertEquals(listOf(1L, 2L, 4L), filtered.map { it.id })
    }
}
