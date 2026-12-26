package com.seven.play7.data

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

/**
 * The shape of a track, for the seek bar to draw.
 *
 * The bars are the real thing: the file is decoded once, off the main thread, and each bucket
 * keeps the loudest sample in that slice of the track. The result is cached on disk under a key
 * made of the track id, its size and its modification time, so a file he replaces is decoded
 * again rather than drawn with the old shape.
 *
 * Nothing here is on the path of playback. A track that cannot be decoded, or has not been
 * decoded yet, gives null and the seek bar draws its flat line, exactly as it looks today.
 */
@Singleton
class WaveformRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val dir: File by lazy { File(context.cacheDir, "waveforms").apply { mkdirs() } }
    private val memory = ConcurrentHashMap<String, FloatArray>()

    suspend fun waveform(track: Track, buckets: Int = BUCKETS): FloatArray? = withContext(Dispatchers.IO) {
        val key = "${keyFor(track)}-$buckets"
        memory[key]?.let { return@withContext it }

        val file = File(dir, "$key.wf")
        if (file.isFile) {
            runCatching { readCache(file, buckets) }.getOrNull()?.let {
                memory[key] = it
                return@withContext it
            }
        }

        val decoded = runCatching { decode(track, buckets) }.getOrNull() ?: return@withContext null
        memory[key] = decoded
        runCatching { writeCache(file, decoded) }
        decoded
    }

    // ---- the decode ----

    private fun decode(track: Track, buckets: Int): FloatArray? {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(context, track.uri, null)
            var index = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    index = i
                    format = f
                    break
                }
            }
            if (index < 0 || format == null) return null
            extractor.selectTrack(index)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return null

            val decoder = MediaCodec.createDecoderByType(mime)
            codec = decoder
            decoder.configure(format, null, null, 0)
            decoder.start()

            val peaks = ArrayList<Pair<Long, Float>>(4096)
            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var floatPcm = false
            var guard = 0

            while (!outputDone && guard++ < 400_000) {
                if (!inputDone) {
                    val inIndex = decoder.dequeueInputBuffer(10_000L)
                    if (inIndex >= 0) {
                        val buffer = decoder.getInputBuffer(inIndex)
                        val size = if (buffer == null) -1 else extractor.readSampleData(buffer, 0)
                        if (size < 0) {
                            decoder.queueInputBuffer(inIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(inIndex, 0, size, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }

                when (val outIndex = decoder.dequeueOutputBuffer(info, 10_000L)) {
                    MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val out = decoder.outputFormat
                        val encoding = if (out.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                            out.getInteger(MediaFormat.KEY_PCM_ENCODING)
                        } else {
                            android.media.AudioFormat.ENCODING_PCM_16BIT
                        }
                        floatPcm = encoding == android.media.AudioFormat.ENCODING_PCM_FLOAT
                    }
                    MediaCodec.INFO_TRY_AGAIN_LATER, MediaCodec.INFO_OUTPUT_BUFFERS_CHANGED -> Unit
                    else -> if (outIndex >= 0) {
                        if (info.size > 0) {
                            val buffer = decoder.getOutputBuffer(outIndex)
                            if (buffer != null) {
                                buffer.position(info.offset)
                                buffer.limit(info.offset + info.size)
                                val peak = if (floatPcm) {
                                    val floats = FloatArray(buffer.remaining() / 4)
                                    buffer.order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(floats)
                                    peakOf(floats.size) { floats[it].toDouble() }
                                } else {
                                    val shorts = ShortArray(buffer.remaining() / 2)
                                    buffer.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(shorts)
                                    peakOf(shorts.size) { shorts[it] / 32_768.0 }
                                }
                                peaks.add(info.presentationTimeUs to peak)
                            }
                        }
                        decoder.releaseOutputBuffer(outIndex, false)
                        if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                    }
                }
            }

            if (peaks.isEmpty()) return null
            val end = peaks.last().first.coerceAtLeast(1L)
            val raw = FloatArray(buckets)
            for ((timeUs, peak) in peaks) {
                val slot = ((timeUs.toDouble() / end) * buckets).toInt().coerceIn(0, buckets - 1)
                if (peak > raw[slot]) raw[slot] = peak
            }
            return normalise(raw)
        } finally {
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            runCatching { extractor.release() }
        }
    }

    private inline fun peakOf(count: Int, value: (Int) -> Double): Float {
        if (count <= 0) return 0f
        var peak = 0.0
        for (i in 0 until count) {
            val v = kotlin.math.abs(value(i))
            if (v > peak) peak = v
        }
        return peak.toFloat().coerceIn(0f, 1f)
    }

    /**
     * One loud transient should not flatten the whole song, so the scale is set by the loud
     * end of the track rather than its single loudest sample. Buckets with nothing in them
     * keep a floor, so the bar never breaks into gaps.
     */
    private fun normalise(raw: FloatArray): FloatArray {
        val sorted = raw.sortedArray()
        val reference = sorted[(sorted.size * 0.95f).toInt().coerceIn(0, sorted.size - 1)]
        if (reference <= 0.0001f) return FloatArray(raw.size) { 0.12f }
        return FloatArray(raw.size) { i ->
            val scaled = raw[i] / reference
            (0.12f + 0.88f * sqrt(scaled.coerceIn(0f, 1f))).coerceIn(0f, 1f)
        }
    }

    // ---- the cache ----

    private fun writeCache(file: File, values: FloatArray) {
        val bytes = ByteArray(values.size)
        for (i in values.indices) bytes[i] = (values[i].coerceIn(0f, 1f) * 255f).toInt().toByte()
        val out = ByteBuffer.allocate(8 + bytes.size).order(ByteOrder.LITTLE_ENDIAN)
        out.put(MAGIC)
        out.putInt(values.size)
        out.put(bytes)
        file.writeBytes(out.array())
    }

    private fun readCache(file: File, buckets: Int): FloatArray? {
        val bytes = file.readBytes()
        if (bytes.size != 8 + buckets) return null
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val magic = ByteArray(4).also { buffer.get(it) }
        if (!magic.contentEquals(MAGIC)) return null
        val count = buffer.int
        if (count != buckets) return null
        return FloatArray(buckets) { (buffer.get().toInt() and 0xFF) / 255f }
    }

    companion object {
        /** How many bars the seek bar is drawn from. Enough for a phone width, and cheap to store. */
        const val BUCKETS = 96

        /**
         * The cache key: the track's identity plus what changes when the file itself changes,
         * so replacing a file at the same path decodes a fresh shape instead of drawing the old.
         */
        fun keyFor(track: Track): String = track.id.toString() + "-" + track.sizeBytes + "-" + track.dateModified
        private val MAGIC = byteArrayOf('S'.code.toByte(), 'V'.code.toByte(), 'W'.code.toByte(), 1)
    }
}
