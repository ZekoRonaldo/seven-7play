package com.seven.play7.playback

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/** What the sleep timer is doing. The screens word it from resources, so nothing here is prose. */
enum class SleepTimerMode { OFF, MINUTES, END_OF_TRACK }

/** The one timer's state: which kind is running, how long was asked for, how long is left. */
data class SleepTimerState(
    val mode: SleepTimerMode = SleepTimerMode.OFF,
    val minutes: Int = 0,
    val remainingMs: Long = 0L,
)

/**
 * The one sleep timer in the app.
 *
 * It used to live inside the player view model, and every screen gets its own view model, so a
 * timer started on the playing screen and the one shown under Settings could disagree. This is
 * a singleton: both screens read the same countdown, and starting or cancelling from either one
 * is what the other sees.
 */
@Singleton
class SleepTimerController @Inject constructor(
    private val player: PlayerConnection,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(SleepTimerState())
    /** Which timer is running, the length asked for, and the countdown left. */
    val state: StateFlow<SleepTimerState> = _state.asStateFlow()

    private var job: Job? = null

    fun start(minutes: Int, endOfTrack: Boolean = false) {
        job?.cancel()
        if (endOfTrack) {
            _state.value = SleepTimerState(SleepTimerMode.END_OF_TRACK, 0, 0L)
            val startingTrack = player.state.value.trackId
            job = scope.launch {
                // The track is over when the player moves to another one. Pausing here is
                // what "end of track" means: the next song starts and is stopped at once.
                while (player.state.value.trackId == startingTrack) delay(250)
                player.pause()
                clear()
            }
            return
        }
        val total = minutes * 60_000L
        _state.value = SleepTimerState(SleepTimerMode.MINUTES, minutes, total)
        job = scope.launch {
            var remaining = total
            while (remaining > 0) {
                delay(1_000)
                remaining -= 1_000
                _state.value = _state.value.copy(remainingMs = remaining)
            }
            player.pause()
            clear()
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
        clear()
    }

    private fun clear() {
        _state.value = SleepTimerState()
    }

    /** mm:ss for the button on the playing screen. */
    fun clock(): String {
        val ms = _state.value.remainingMs
        if (ms <= 0) return ""
        val totalSeconds = (ms + 999) / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return if (minutes >= 60) {
            "${minutes / 60}h${(minutes % 60).toString().padStart(2, '0')}"
        } else {
            "$minutes:${seconds.toString().padStart(2, '0')}"
        }
    }
}
