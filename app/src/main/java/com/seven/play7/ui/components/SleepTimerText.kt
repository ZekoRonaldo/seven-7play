package com.seven.play7.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.seven.play7.R

/**
 * How a sleep timer reads, in one place.
 *
 * The timer can be set from the five presets on the Sleep Timer screen or typed in seconds, so
 * both the running label and the quick picker on the playing screen word it through here. That
 * is what makes the countdown say the same thing whichever way it was set.
 */

/** mm:ss left, or h:mm past the hour, for the countdown itself. */
fun sleepClock(ms: Long): String {
    val totalSeconds = (ms + 999) / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return if (minutes >= 60) {
        "${minutes / 60}h${(minutes % 60).toString().padStart(2, '0')}"
    } else {
        "$minutes:${seconds.toString().padStart(2, '0')}"
    }
}

/**
 * How long the timer was set for: "45 s" under a minute, "30 min" on a whole minute, and
 * "1:30" for anything in between, which is what a typed length usually is.
 */
@Composable
fun sleepLengthLabel(totalMs: Long): String {
    val seconds = totalMs / 1000
    return when {
        seconds < 60 -> stringResource(R.string.seconds_short, seconds.toInt())
        seconds % 60 == 0L -> stringResource(R.string.minutes_short, (seconds / 60).toInt())
        else -> sleepClock(totalMs)
    }
}
