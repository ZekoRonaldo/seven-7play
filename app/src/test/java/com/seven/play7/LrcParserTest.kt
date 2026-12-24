package com.seven.play7

import com.seven.play7.data.LyricsLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LrcParserTest {

    private val loader = LyricsLoader()

    @Test
    fun `parses timestamps and text`() {
        val lrc = """
            [00:12.34]First line
            [00:15.00]Second line
            [01:02.5]Third line
        """.trimIndent()
        val lines = loader.parseLrc(lrc)
        assertEquals(3, lines.size)
        assertEquals(12_340L, lines[0].timeMs)
        assertEquals("First line", lines[0].text)
        assertEquals(62_500L, lines[2].timeMs)
    }

    @Test
    fun `expands repeated timestamps on one line`() {
        val lines = loader.parseLrc("[00:10.00][00:20.00]Chorus")
        assertEquals(2, lines.size)
        assertEquals(10_000L, lines[0].timeMs)
        assertEquals(20_000L, lines[1].timeMs)
        assertTrue(lines.all { it.text == "Chorus" })
    }

    @Test
    fun `ignores lines without timestamps`() {
        val lines = loader.parseLrc("no timestamp here\n[00:01.00]Real line")
        assertEquals(1, lines.size)
        assertEquals("Real line", lines[0].text)
    }

    @Test
    fun `sorts out of order timestamps`() {
        val lines = loader.parseLrc("[00:30.00]Later\n[00:05.00]Earlier")
        assertEquals("Earlier", lines[0].text)
        assertEquals("Later", lines[1].text)
    }
}
