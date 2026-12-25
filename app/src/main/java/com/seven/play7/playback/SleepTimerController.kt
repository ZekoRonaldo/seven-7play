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

    private val _remainingMs = MutableStateFlow(0L)
    val remainingMs: StateFlow<Long> = _remainingMs.asStateFlow()

    /** "30 min" or "End of track" while a timer runs, null when none does. */
    private val _label = MutableStateFlow<String?>(null)
    val label: StateFlow<String?> = _label.asStateFlow()

    private var job: Job? = null

    fun start(minutes: Int, endOfTrack: Boolean = false) {
        job?.cancel()
        if (endOfTrack) {
            _label.value = "End of track"
            _remainingMs.value = 0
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
        _label.value = "$minutes min"
        job = scope.launch {
            var remaining = total
            _remainingMs.value = remaining
            while (remaining > 0) {
                delay(1_000)
                remaining -= 1_000
                _remainingMs.value = remaining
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
        _label.value = null
        _remainingMs.value = 0
    }

    /** mm:ss for the button on the playing screen. */
    fun clock(): String {
        val ms = _remainingMs.value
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
