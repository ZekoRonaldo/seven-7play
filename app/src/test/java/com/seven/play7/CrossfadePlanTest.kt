package com.seven.play7

import android.net.Uri
import com.seven.play7.data.Track
import com.seven.play7.data.WaveformRepository
import com.seven.play7.playback.CrossfadePlan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The rules that decide a crossfade, and the key that decides whether a cached waveform is
 * still the right one. Neither needs a phone: the audio itself is exercised on the device.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CrossfadePlanTest {

    private fun start(
        playing: Boolean = true,
        positionMs: Long = 90_000L,
        durationMs: Long = 96_000L,
        crossfadeMs: Long = 6_000L,
        hasNextTrack: Boolean = true,
        repeatOne: Boolean = false,
        endOfTrackTimer: Boolean = false,
        tailRunning: Boolean = false,
    ) = CrossfadePlan.shouldStart(
        playing = playing,
        positionMs = positionMs,
        durationMs = durationMs,
        crossfadeMs = crossfadeMs,
        hasNextTrack = hasNextTrack,
        repeatOne = repeatOne,
        endOfTrackTimer = endOfTrackTimer,
        tailRunning = tailRunning,
    )

    @Test
    fun startsOnlyInsideTheLastFewSeconds() {
        assertFalse("too early in the track", start(positionMs = 50_000L))
        assertTrue("six seconds left with a six second fade", start(positionMs = 90_000L))
        assertTrue("three seconds left", start(positionMs = 93_000L))
    }

    @Test
    fun zeroMeansOff() {
        assertFalse(start(positionMs = 95_000L, crossfadeMs = 0L))
        assertEquals(0L, CrossfadePlan.fadeLengthMs(0))
        assertEquals(12_000L, CrossfadePlan.fadeLengthMs(12))
        assertEquals(12_000L, CrossfadePlan.fadeLengthMs(40))
    }

    @Test
    fun neverFadesWhenThereIsNothingToBlendInto() {
        assertFalse("last track in the queue", start(hasNextTrack = false))
        assertFalse("repeating one track", start(repeatOne = true))
        assertFalse("stop at the end of this track", start(endOfTrackTimer = true))
    }

    @Test
    fun pausesAndShorterTracksAreLeftAlone() {
        assertFalse("paused", start(playing = false))
        assertFalse("a fade already running", start(tailRunning = true))
        assertFalse("track shorter than twice the fade", start(durationMs = 10_000L, positionMs = 8_000L))
        assertFalse("unknown duration", start(durationMs = 0L))
    }

    @Test
    fun waveformCacheKeyChangesWhenTheFileDoes() {
        val original = track(size = 8_500_000L, modified = 1_700_000_000L)
        val replacedSameName = track(size = 9_100_000L, modified = 1_700_000_500L)
        val untouched = track(size = 8_500_000L, modified = 1_700_000_000L)
        assertNotEquals(
            "a replaced file must not reuse the old shape",
            key(original),
            key(replacedSameName),
        )
        assertEquals("the same file keeps its shape", key(original), key(untouched))
    }

    private fun key(track: Track): String = WaveformRepository.keyFor(track)

    private fun track(size: Long, modified: Long) = Track(
        id = 7,
        title = "Believer",
        artist = "Imagine Dragons",
        album = "Evolve",
        albumId = 11,
        durationMs = 204_000L,
        uri = Uri.parse("content://media/external/audio/media/7"),
        path = "/storage/emulated/0/Music/Believer.mp3",
        folder = "/storage/emulated/0/Music",
        trackNumber = 1,
        year = 2017,
        mimeType = "audio/mpeg",
        bitrate = 320_000,
        sampleRate = 44_100,
        sizeBytes = size,
        genre = "Rock",
        dateModified = modified,
    )
}
