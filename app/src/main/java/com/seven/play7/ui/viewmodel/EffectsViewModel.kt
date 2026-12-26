package com.seven.play7.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.seven.play7.playback.EffectsHandle
import com.seven.play7.playback.PlayerConnection
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * The equaliser and effects screens read the engine through the player connection, not by
 * injecting the effects controller themselves, so the UI still has one way in.
 */
@HiltViewModel
class EffectsViewModel @Inject constructor(
    connection: PlayerConnection,
) : ViewModel() {
    val effects: EffectsHandle = connection.effects
}
