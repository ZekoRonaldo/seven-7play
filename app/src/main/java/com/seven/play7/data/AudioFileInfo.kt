package com.seven.play7.data

import android.media.MediaExtractor
import android.media.MediaFormat

/** Real per-file audio facts that MediaStore does not expose (sample rate, exact bitrate). */
object AudioFileInfo {

    data class Info(val sampleRate: Int = 0, val bitrate: Int = 0, val channelCount: Int = 0, val mime: String = "")

    fun read(path: String, fallbackMime: String = ""): Info {
        if (path.isBlank()) return Info(mime = fallbackMime)
        val extractor = MediaExtractor()
        return runCatching {
            extractor.setDataSource(path)
            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                if (!mime.startsWith("audio/")) continue
                return Info(
                    sampleRate = format.getIntOrZero(MediaFormat.KEY_SAMPLE_RATE),
                    bitrate = format.getIntOrZero(MediaFormat.KEY_BIT_RATE),
                    channelCount = format.getIntOrZero(MediaFormat.KEY_CHANNEL_COUNT),
                    mime = mime,
                )
            }
            Info(mime = fallbackMime)
        }.also { extractor.release() }.getOrDefault(Info(mime = fallbackMime))
    }

    private fun MediaFormat.getIntOrZero(key: String): Int =
        if (containsKey(key)) runCatching { getInteger(key) }.getOrDefault(0) else 0
}
