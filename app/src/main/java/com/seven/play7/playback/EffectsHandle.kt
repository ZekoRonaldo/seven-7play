package com.seven.play7.playback

import kotlinx.coroutines.flow.StateFlow

/**
 * The effects half of the audio engine, as the UI is allowed to see it: one state flow and the
 * commands that change it.
 *
 * The equaliser, the bass boost, the virtualiser, the loudness control and the balance all
 * live on the device's audio session, which belongs to the playback service. A screen that
 * injected [EffectsController] itself was reaching into the engine from the outside, past the
 * one connection the design says the UI talks to the player through. This handle is created by
 * [PlayerConnection] and handed out from there, so there is still exactly one door.
 */
class EffectsHandle internal constructor(
    private val controller: EffectsController,
) {
    val state: StateFlow<EffectsController.State> get() = controller.state

    fun setEnabled(enabled: Boolean) = controller.setEnabled(enabled)

    fun setBand(index: Int, level: Int) = controller.setBand(index, level)

    fun applyPreset(name: String) = controller.applyPreset(name)

    fun setPreamp(value: Int) = controller.setPreamp(value)

    fun setBass(strength: Int) = controller.setBass(strength)

    fun setVirtualizer(on: Boolean) = controller.setVirtualizer(on)

    fun setLoudness(on: Boolean) = controller.setLoudness(on)

    fun setBalance(balance: Float) = controller.setBalance(balance)
}
