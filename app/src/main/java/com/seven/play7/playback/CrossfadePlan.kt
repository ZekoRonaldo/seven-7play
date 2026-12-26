package com.seven.play7.playback

/**
 * When a crossfade may start, kept as plain rules so they can be tested without a phone.
 *
 * The service asks this every 150 ms; everything here is a condition on numbers and flags, and
 * a crossfade only starts when all of them hold. Every "no" leaves the track to end the way it
 * always does, so a wrong answer here can only mean no fade, never a cut track.
 */
object CrossfadePlan {

    /** How close to the end the fade begins, from the length he chose. */
    fun fadeLengthMs(seconds: Int): Long = seconds.coerceIn(0, 12) * 1000L

    fun shouldStart(
        playing: Boolean,
        positionMs: Long,
        durationMs: Long,
        crossfadeMs: Long,
        hasNextTrack: Boolean,
        repeatOne: Boolean,
        endOfTrackTimer: Boolean,
        tailRunning: Boolean,
    ): Boolean {
        if (crossfadeMs <= 0L) return false          // off is off
        if (tailRunning) return false                // one fade at a time
        if (!playing) return false
        if (!hasNextTrack) return false              // nothing to blend into
        if (repeatOne) return false                  // repeating one track does not blend into itself
        if (endOfTrackTimer) return false            // he asked it to stop at the end of this track
        if (durationMs <= 0L || positionMs <= 0L) return false
        // A track shorter than twice the fade has no room: the fade would swallow it whole.
        if (durationMs < crossfadeMs * 2L) return false
        return durationMs - positionMs <= crossfadeMs
    }
}
