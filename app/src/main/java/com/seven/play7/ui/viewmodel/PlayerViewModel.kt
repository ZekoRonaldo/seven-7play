package com.seven.play7.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seven.play7.data.SettingsRepository
import com.seven.play7.data.Track
import com.seven.play7.playback.PlayerConnection
import com.seven.play7.playback.SleepTimerController
import com.seven.play7.playback.SleepTimerState
import com.seven.play7.playback.PlayerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val player: PlayerConnection,
    private val settings: SettingsRepository,
    // One timer for the whole app, so the playing screen and Settings cannot disagree.
    private val sleepTimer: SleepTimerController,
) : ViewModel() {

    val state: StateFlow<PlayerUiState> get() = player.state

    val sleep: StateFlow<SleepTimerState> get() = sleepTimer.state

    /** Band levels for the visualiser, taken from the pipeline through the connection. */
    val levels: StateFlow<FloatArray> get() = player.audioLevels

    init {
        player.connect()
    }

    fun playQueue(tracks: List<Track>, startIndex: Int) {
        player.playQueue(tracks, startIndex, state.value.shuffle)
    }

    fun toggle() = player.toggle()
    fun next() = player.next()
    fun previous() = player.previous()
    fun seekTo(ms: Long) = player.seekTo(ms)
    fun seekToIndex(index: Int) = player.seekToIndex(index)
    fun addToQueue(track: Track) = player.addToQueue(track)
    fun playNext(track: Track) = player.playNext(track)
    fun removeFromQueue(index: Int) = player.removeFromQueue(index)
    fun moveInQueue(from: Int, to: Int) = player.moveInQueue(from, to)
    fun clearQueue() = player.clearQueue()

    fun toggleShuffle() {
        player.setShuffle(!state.value.shuffle)
    }

    fun cycleRepeat() {
        val next = when (state.value.repeatMode) {
            androidx.media3.common.Player.REPEAT_MODE_OFF -> androidx.media3.common.Player.REPEAT_MODE_ALL
            androidx.media3.common.Player.REPEAT_MODE_ALL -> androidx.media3.common.Player.REPEAT_MODE_ONE
            else -> androidx.media3.common.Player.REPEAT_MODE_OFF
        }
        player.setRepeat(next)
    }

    fun setSpeed(speed: Float) {
        player.setSpeed(speed)
        viewModelScope.launch { settings.setPlaybackSpeed(speed) }
    }

    /** [seconds] is the length asked for; end of track ignores it. */
    fun startSleepTimer(seconds: Long, endOfTrack: Boolean = false) = sleepTimer.start(seconds, endOfTrack)

    fun cancelSleepTimer() = sleepTimer.cancel()
}
