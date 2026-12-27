package com.seven.play7

import com.seven.play7.playback.EffectsController
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The two facts the effects screens word themselves from, kept apart.
 *
 * The equaliser screen used to say "this device does not expose an equalizer" whenever it had
 * none, including the ordinary case where nothing was playing yet and the player had no audio
 * session to attach to. This holds that line: an unset session is not an attempt, and only a
 * real attempt that failed is a device that cannot.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EffectsControllerTest {

    @Test
    fun anUnsetSessionIsNotAnAttempt() {
        val controller = EffectsController()
        controller.attach(0)
        assertFalse(controller.state.value.attempted)
        assertFalse(controller.state.value.attached)
    }

    @Test
    fun aRealSessionThatCannotBeBuiltIsAnAttempt() {
        val controller = EffectsController()
        // There is no audio effect stack under the test runner, which is the same shape as a
        // phone refusing the effect: the attempt happened and did not produce an equalizer.
        controller.attach(4242)
        assertTrue(controller.state.value.attempted)
        assertFalse(controller.state.value.attached)
    }

    @Test
    fun settingsSurviveAFailedAttach() {
        val controller = EffectsController()
        controller.setBalance(0.4f)
        controller.attach(4242)
        // The balance is a processor rather than a device effect, so it must not be lost when
        // the effects are rebuilt or refused.
        assertTrue(controller.state.value.balance == 0.4f)
    }
}
