package com.seven.play7

import com.seven.play7.ui.components.shouldPlayBackground
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The moving background must not decode when nobody is looking at it.
 *
 * A video behind Now Playing that keeps decoding in his pocket is a battery complaint waiting
 * to happen, and it would be a fair one. This is the whole rule in one place: on screen, and
 * either the music is playing or the first frame has not been drawn yet.
 */
class BackgroundPlaybackRuleTest {

    @Test
    fun itRunsWhileTheMusicPlaysOnScreen() {
        assertTrue(shouldPlayBackground(onScreen = true, playing = true, rendered = true))
        assertTrue(shouldPlayBackground(onScreen = true, playing = true, rendered = false))
    }

    @Test
    fun itStopsWhenTheScreenGoesOffOrTheAppGoesBack() {
        assertFalse("screen off must stop the decode", shouldPlayBackground(onScreen = false, playing = true, rendered = true))
        assertFalse("app in the background must stop it", shouldPlayBackground(onScreen = false, playing = true, rendered = false))
        assertFalse(shouldPlayBackground(onScreen = false, playing = false, rendered = true))
    }

    @Test
    fun itDoesNotRunBehindAPausedSong() {
        assertFalse(
            "a paused song with a frame already drawn must not decode",
            shouldPlayBackground(onScreen = true, playing = false, rendered = true),
        )
    }

    @Test
    fun itDecodesOneFrameSoAPausedSongIsNotAnEmptyRectangle() {
        assertTrue(
            "with nothing drawn yet, one frame is decoded and then it stops",
            shouldPlayBackground(onScreen = true, playing = false, rendered = false),
        )
    }
}
