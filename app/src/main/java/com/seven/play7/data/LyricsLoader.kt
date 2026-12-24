package com.seven.play7.data

import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

data class LyricLine(val timeMs: Long, val text: String)

data class Lyrics(val lines: List<LyricLine>, val synced: Boolean, val source: String) {
    companion object {
        val EMPTY = Lyrics(emptyList(), false, "none")
    }
}

@Singleton
class LyricsLoader @Inject constructor() {

    fun load(track: Track): Lyrics {
        lrcBeside(track)?.let { return it }
        embedded(track)?.let { return it }
        return Lyrics.EMPTY
    }

    /** .lrc file next to the audio file, or in a lyrics/ folder beside it. */
    private fun lrcBeside(track: Track): Lyrics? {
        if (track.path.isBlank()) return null
        val audio = File(track.path)
        val base = audio.nameWithoutExtension
        val parent = audio.parentFile ?: return null
        val candidates = listOf(
            File(parent, "$base.lrc"),
            File(parent, "$base.LRC"),
            File(File(parent, "lyrics"), "$base.lrc"),
        )
        val file = candidates.firstOrNull { it.exists() && it.canRead() } ?: return null
        val text = runCatching { file.readText() }.getOrNull() ?: return null
        val lines = parseLrc(text)
        if (lines.isEmpty()) return null
        return Lyrics(lines, true, "lrc file")
    }

    /** ID3v2 USLT frame (unsynchronised lyrics) read straight from the file. */
    private fun embedded(track: Track): Lyrics? {
        val text = readId3Lyrics(track.path) ?: return null
        val parsed = parseLrc(text)
        return if (parsed.isNotEmpty()) {
            Lyrics(parsed, true, "embedded")
        } else {
            Lyrics(text.lines().filter { it.isNotBlank() }.map { LyricLine(-1, it.trim()) }, false, "embedded")
        }
    }

    private fun readId3Lyrics(path: String): String? {
        val file = File(path)
        if (!file.exists() || !file.canRead()) return null
        return runCatching {
            file.inputStream().use { input ->
                val header = ByteArray(10)
                if (input.read(header) != 10) return null
                if (header[0] != 'I'.code.toByte() || header[1] != 'D'.code.toByte() || header[2] != '3'.code.toByte()) return null
                val version = header[3].toInt()
                val size = ((header[6].toInt() and 0x7F) shl 21) or
                    ((header[7].toInt() and 0x7F) shl 14) or
                    ((header[8].toInt() and 0x7F) shl 7) or
                    (header[9].toInt() and 0x7F)
                val body = ByteArray(size)
                var read = 0
                while (read < size) {
                    val n = input.read(body, read, size - read)
                    if (n <= 0) break
                    read += n
                }
                var offset = 0
                while (offset + 10 <= body.size) {
                    val id = String(body, offset, 4, Charsets.ISO_8859_1)
                    if (!id.all { it.isLetterOrDigit() }) break
                    val frameSize = if (version >= 4) {
                        ((body[offset + 4].toInt() and 0x7F) shl 21) or
                            ((body[offset + 5].toInt() and 0x7F) shl 14) or
                            ((body[offset + 6].toInt() and 0x7F) shl 7) or
                            (body[offset + 7].toInt() and 0x7F)
                    } else {
                        ((body[offset + 4].toInt() and 0xFF) shl 24) or
                            ((body[offset + 5].toInt() and 0xFF) shl 16) or
                            ((body[offset + 6].toInt() and 0xFF) shl 8) or
                            (body[offset + 7].toInt() and 0xFF)
                    }
                    if (frameSize <= 0 || offset + 10 + frameSize > body.size) break
                    if (id == "USLT") {
                        val payload = body.copyOfRange(offset + 10, offset + 10 + frameSize)
                        if (payload.size > 4) {
                            val encoding = payload[0].toInt()
                            val rest = payload.copyOfRange(4, payload.size)
                            return when (encoding) {
                                1 -> String(rest, Charsets.UTF_16)
                                2 -> String(rest, Charsets.UTF_16BE)
                                3 -> String(rest, Charsets.UTF_8)
                                else -> String(rest, Charsets.ISO_8859_1)
                            }.trim('\u0000')
                        }
                    }
                    offset += 10 + frameSize
                }
                null
            }
        }.getOrNull()
    }

    fun parseLrc(text: String): List<LyricLine> {
        val out = ArrayList<LyricLine>()
        val regex = Regex("\\[(\\d{1,2}):(\\d{2})(?:[.:](\\d{1,3}))?]")
        text.lines().forEach { raw ->
            val matches = regex.findAll(raw).toList()
            if (matches.isEmpty()) return@forEach
            val content = raw.substring(matches.last().range.last + 1).trim()
            if (content.isEmpty()) return@forEach
            matches.forEach { m ->
                val minutes = m.groupValues[1].toLongOrNull() ?: 0
                val seconds = m.groupValues[2].toLongOrNull() ?: 0
                val fractionRaw = m.groupValues[3]
                val fraction = fractionRaw.toLongOrNull() ?: 0
                val ms = minutes * 60_000 + seconds * 1_000 + when (fractionRaw.length) {
                    1 -> fraction * 100
                    2 -> fraction * 10
                    else -> fraction
                }
                out += LyricLine(ms, content)
            }
        }
        return out.sortedBy { it.timeMs }
    }
}
