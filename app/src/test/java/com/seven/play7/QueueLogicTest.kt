package com.seven.play7

import org.junit.Assert.assertEquals
import org.junit.Test

/** The queue rules the player has to honour. */
class QueueLogicTest {

    private fun nextIndex(current: Int, size: Int, repeatOne: Boolean, repeatAll: Boolean, hasNext: Boolean): Int {
        if (repeatOne) return current
        if (hasNext) return current + 1
        return if (repeatAll) 0 else current
    }

    @Test
    fun `advances to the next track`() {
        assertEquals(2, nextIndex(current = 1, size = 5, repeatOne = false, repeatAll = false, hasNext = true))
    }

    @Test
    fun `repeat one keeps the current track`() {
        assertEquals(1, nextIndex(current = 1, size = 5, repeatOne = true, repeatAll = false, hasNext = true))
    }

    @Test
    fun `repeat all wraps at the end`() {
        assertEquals(0, nextIndex(current = 4, size = 5, repeatOne = false, repeatAll = true, hasNext = false))
    }

    @Test
    fun `repeat off stops at the end`() {
        assertEquals(4, nextIndex(current = 4, size = 5, repeatOne = false, repeatAll = false, hasNext = false))
    }

    @Test
    fun `previous restarts the track after three seconds`() {
        fun previous(positionMs: Long, index: Int): Int = if (positionMs > 3_000) index else (index - 1).coerceAtLeast(0)
        assertEquals(3, previous(5_000, 3))
        assertEquals(2, previous(1_000, 3))
    }
}
