package com.seven.play7

import com.seven.play7.ui.components.LiveBackground
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The stored form of the choice, and the size of the clips that ship inside the app.
 *
 * The size guard is the point: the moving background and the opening are the only two
 * media assets in the project, and they are what took the APK from 8.28 MB. A clip that
 * quietly grows back to full quality fails here instead of in a build nobody measured.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LiveBackgroundTest {

    @Test
    fun theStoredFormRoundTrips() {
        listOf(
            LiveBackground.Off,
            LiveBackground.Eagle,
            LiveBackground.Picked("content://media/external/video/media/42"),
        ).forEach { choice ->
            assertEquals(choice.stored, LiveBackground.parse(choice.stored).stored)
        }
    }

    @Test
    fun theDefaultIsTheEagle() {
        assertEquals(LiveBackground.Eagle, LiveBackground.DEFAULT)
        assertEquals(LiveBackground.Eagle.stored, LiveBackground.parse(null).stored)
    }

    @Test
    fun anUnknownValueFallsBackToOffRatherThanACrash() {
        assertEquals(LiveBackground.Off.stored, LiveBackground.parse("snow_leopard").stored)
        assertEquals(LiveBackground.Off.stored, LiveBackground.parse("picked:").stored)
        assertEquals(LiveBackground.Off.stored, LiveBackground.parse("").stored)
    }

    @Test
    fun theShippedClipsAreMp4AndStayInsideTheirSizeCap() {
        val resources = RuntimeEnvironment.getApplication().resources
        // Eagle: the Now Playing background. Intro: the opening, picture and tone together.
        val clips = mapOf(
            R.raw.live_eagle to 340 * 1024,
            R.raw.intro_leopard to 540 * 1024,
        )
        clips.forEach { (id, cap) ->
            val bytes = resources.openRawResource(id).use { it.readBytes() }
            assertEquals("raw resource $id is not an MP4", "ftyp", String(bytes, 4, 4, Charsets.US_ASCII))
            assertTrue(
                "raw resource $id is ${bytes.size} bytes, over its $cap byte cap",
                bytes.size <= cap,
            )
        }
    }

    @Test
    fun theOpeningHasNoSoundOfItsOwn() {
        val bytes = RuntimeEnvironment.getApplication().resources
            .openRawResource(R.raw.intro_leopard).use { it.readBytes() }
        // The clip arrived with its own audio track. It was stripped out, and the launch tone
        // is synthesised instead, so the opening must carry no sound of its own.
        assertTrue(
            "the opening still has an audio track; its own sound was supposed to be stripped",
            !String(bytes, Charsets.ISO_8859_1).contains("mp4a"),
        )
    }

    /**
     * The launch tone is generated, so it can be checked exactly: the right length, quiet at
     * both ends (a tone that starts or ends mid-wave clicks), no clipping, and no jump between
     * neighbouring samples big enough to hear as a pop.
     */
    @Test
    fun theLaunchToneIsShortAndEndsQuietly() {
        val samples = com.seven.play7.ui.screens.LaunchTone.samples()
        val expected = (44_100 * 1.15).toInt()
        assertTrue("tone is ${samples.size} samples, expected about $expected", kotlin.math.abs(samples.size - expected) <= 2)
        assertEquals("the tone must start at silence", 0, samples.first().toInt())
        assertEquals("the tone must end at silence", 0, samples.last().toInt())
        val peak = samples.maxOf { kotlin.math.abs(it.toInt()) }
        assertTrue("tone peaks at $peak, which clips or is inaudible", peak in 12_000..26_000)
        val biggestJump = (1 until samples.size).maxOf { i ->
            kotlin.math.abs(samples[i].toInt() - samples[i - 1].toInt())
        }
        assertTrue("the tone jumps by $biggestJump between samples, which is a click", biggestJump < 4_000)
    }
}
