package com.seven.play7.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seven.play7.data.SettingsRepository
import com.seven.play7.data.Track
import com.seven.play7.playback.PlayerConnection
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
) : ViewModel() {

    val state: StateFlow<PlayerUiState> get() = player.state

    private val _sleepRemainingMs = MutableStateFlow(0L)
    val sleepRemainingMs: StateFlow<Long> = _sleepRemainingMs.asStateFlow()

    private val _sleepLabel = MutableStateFlow<String?>(null)
    val sleepLabel: StateFlow<String?> = _sleepLabel.asStateFlow()

    private var sleepJob: Job? = null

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

    /** [minutes] 0 means "end of current track". */
    fun startSleepTimer(minutes: Int, endOfTrack: Boolean = false) {
        sleepJob?.cancel()
        if (endOfTrack) {
            _sleepLabel.value = "End of track"
            _sleepRemainingMs.value = 0
            sleepJob = viewModelScope.launch {
                while (state.value.isPlaying) delay(500)
                player.pause()
                _sleepLabel.value = null
            }
            return
        }
        val total = minutes * 60_000L
        _sleepLabel.value = "$minutes min"
        sleepJob = viewModelScope.launch {
            var remaining = total
            _sleepRemainingMs.value = remaining
            while (remaining > 0) {
                delay(1_000)
                remaining -= 1_000
                _sleepRemainingMs.value = remaining
            }
            player.pause()
            _sleepLabel.value = null
            _sleepRemainingMs.value = 0
        }
    }

    fun cancelSleepTimer() {
        sleepJob?.cancel()
        sleepJob = null
        _sleepLabel.value = null
        _sleepRemainingMs.value = 0
    }
}
