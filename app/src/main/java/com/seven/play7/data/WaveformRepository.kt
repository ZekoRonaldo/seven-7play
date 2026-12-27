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
 * Three ways in, because 1.0.20 had only one and left most of his library without a shape:
 *
 * - A file that is already PCM (a WAV, or a render exported from an editor) reports audio/raw.
 *   There is no decoder for it, MediaCodec refuses it, and the whole decode used to be thrown
 *   away with it. Those files are now read straight out of the file, sample by sample.
 * - A file whose uri the parser will not open directly is opened again through a file
 *   descriptor, which is the same file by another door.
 * - Everything else goes through the phone's own decoder, the same one the player uses.
 *
 * Buckets are counted in decoded samples, not in timestamps, so a file whose parser reports no
 * sample times still gets its real shape rather than one tall bar and a flat line.
 *
 * Nothing here is on the path of playback. A track that cannot be decoded gives null and the
 * seek bar draws its flat line, exactly as it looks without a waveform.
 */
@Singleton
class WaveformRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val dir: File by lazy { File(context.cacheDir, "waveforms").apply { mkdirs() } }
    private val memory = ConcurrentHashMap<String, FloatArray>()

    suspend fun waveform(track: Track, buckets: Int = BUCKETS): FloatArray? = withContext(Dispatchers.IO) {
        val key = keyFor(track) + "-" + buckets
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
        val platform = runCatching { MediaExtractor() }.getOrNull() ?: return null
        var ok = runCatching { platform.setDataSource(context, track.uri, null) }.isSuccess
        if (!ok) {
            // Some providers hand back a uri the extractor will not open directly but will open
            // from a descriptor, which is the same file by another door.
            ok = runCatching {
                context.contentResolver.openAssetFileDescriptor(track.uri, "r")?.use { afd ->
                    platform.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                platform.trackCount > 0
            }.getOrDefault(false)
        }
        if (!ok) {
            runCatching { platform.release() }
            return null
        }
        return decodeWith(PlatformSource(platform), track, buckets)
    }

    /**
     * Decodes [source] and buckets the peaks by the number of frames actually decoded.
     *
     * The buckets are counted in samples rather than read from the timestamps, because
     * timestamps are the one thing parsers disagree about: a file whose sample times are all
     * zero would otherwise put every peak in the first bucket and draw a flat line that looks
     * exactly like a failed decode.
     */
    private fun decodeWith(source: AudioSource, track: Track, buckets: Int): FloatArray? {
        var codec: MediaCodec? = null
        try {
            var index = -1
            var format: MediaFormat? = null
            for (i in 0 until source.trackCount) {
                val candidate = source.trackFormat(i) ?: continue
                if (candidate.getString(MediaFormat.KEY_MIME).orEmpty().startsWith("audio/")) {
                    index = i
                    format = candidate
                    break
                }
            }
            val chosen = format ?: return null
            if (index < 0) return null
            source.select(index)

            val mime = chosen.getString(MediaFormat.KEY_MIME) ?: return null

            // Raw PCM has no decoder: audio/raw is what a WAV, or a render exported from an
            // editor, reports, and asking MediaCodec for a decoder for it throws. That was the
            // hole in 1.0.20: those files played perfectly and drew a flat bar forever. They are
            // read straight out of the file instead.
            if (mime == "audio/raw" || mime == "audio/pcm") {
                return rawPcm(source, chosen, buckets)
            }

            val decoder = MediaCodec.createDecoderByType(mime)
            codec = decoder
            decoder.configure(chosen, null, null, 0)
            decoder.start()

            val peaks = ArrayList<Float>(8192)
            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var floatPcm = false
            var channels = if (chosen.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                chosen.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceIn(1, 8)
            } else {
                2
            }
            var guard = 0

            while (!outputDone && guard++ < 400_000) {
                if (!inputDone) {
                    val inIndex = decoder.dequeueInputBuffer(10_000L)
                    if (inIndex >= 0) {
                        val buffer = decoder.getInputBuffer(inIndex)
                        val size = if (buffer == null) -1 else source.readSampleData(buffer)
                        if (size < 0) {
                            decoder.queueInputBuffer(inIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(inIndex, 0, size, source.sampleTimeUs(), 0)
                            source.advance()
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
                        if (out.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            channels = out.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceIn(1, 8)
                        }
                    }
                    MediaCodec.INFO_TRY_AGAIN_LATER, MediaCodec.INFO_OUTPUT_BUFFERS_CHANGED -> Unit
                    else -> if (outIndex >= 0) {
                        if (info.size > 0) {
                            val buffer = decoder.getOutputBuffer(outIndex)
                            if (buffer != null) {
                                buffer.position(info.offset)
                                buffer.limit(info.offset + info.size)
                                // One buffer is one peak. Buffers are a few milliseconds each, so
                                // this is the shape of the file at a finer grain than the bar.
                                val peak = if (floatPcm) {
                                    val floats = FloatArray(buffer.remaining() / 4)
                                    buffer.order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(floats)
                                    peakOf(floats.size) { floats[it].toDouble() }
                                } else {
                                    val shorts = ShortArray(buffer.remaining() / 2)
                                    buffer.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(shorts)
                                    peakOf(shorts.size) { shorts[it] / 32_768.0 }
                                }
                                peaks.add(peak)
                            }
                        }
                        decoder.releaseOutputBuffer(outIndex, false)
                        if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                    }
                }
            }

            if (peaks.isEmpty()) return null

            val raw = FloatArray(buckets)
            val total = peaks.size
            for (i in 0 until total) {
                val slot = ((i.toDouble() / total) * buckets).toInt().coerceIn(0, buckets - 1)
                if (peaks[i] > raw[slot]) raw[slot] = peaks[i]
            }
            return normalise(raw)
        } finally {
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            source.close()
        }
    }

    /**
     * Peaks for a file that is already PCM: read the samples and take the loudest in each slice,
     * with no decoder involved because there is nothing to decode.
     */
    private fun rawPcm(source: AudioSource, format: MediaFormat, buckets: Int): FloatArray? {
        val floatPcm = format.containsKey(MediaFormat.KEY_PCM_ENCODING) &&
            format.getInteger(MediaFormat.KEY_PCM_ENCODING) == android.media.AudioFormat.ENCODING_PCM_FLOAT
        val peaks = ArrayList<Float>(8192)
        val scratch = ByteBuffer.allocate(64 * 1024).order(ByteOrder.LITTLE_ENDIAN)
        var guard = 0
        while (guard++ < 400_000) {
            scratch.clear()
            val size = runCatching { source.readSampleData(scratch) }.getOrDefault(-1)
            if (size < 0) break
            if (size > 0) {
                scratch.limit(size)
                val peak = if (floatPcm) {
                    val floats = FloatArray(size / 4)
                    scratch.asFloatBuffer().get(floats)
                    peakOf(floats.size) { floats[it].toDouble() }
                } else {
                    val shorts = ShortArray(size / 2)
                    scratch.asShortBuffer().get(shorts)
                    peakOf(shorts.size) { shorts[it] / 32_768.0 }
                }
                peaks.add(peak)
            }
            if (!runCatching { source.advance() }.getOrDefault(false)) break
        }
        if (peaks.isEmpty()) return null
        val raw = FloatArray(buckets)
        for (i in peaks.indices) {
            val slot = ((i.toDouble() / peaks.size) * buckets).toInt().coerceIn(0, buckets - 1)
            if (peaks[i] > raw[slot]) raw[slot] = peaks[i]
        }
        return normalise(raw)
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
     * One loud transient should not flatten the whole song, so the scale is set by the loud end
     * of the track rather than its single loudest sample. Buckets with nothing in them keep a
     * floor, so the bar never breaks into gaps.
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
        // Written beside the real file and then renamed, so a half-written cache can never be
        // read back as a shape.
        val temp = File(file.parentFile, file.name + ".tmp")
        temp.writeBytes(out.array())
        if (!temp.renameTo(file)) {
            file.writeBytes(out.array())
            temp.delete()
        }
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

    // ---- the two parsers behind one face ----

    private interface AudioSource {
        val trackCount: Int
        fun trackFormat(index: Int): MediaFormat?
        fun select(index: Int)
        fun sampleTimeUs(): Long
        fun readSampleData(buffer: ByteBuffer): Int
        fun advance(): Boolean
        fun close()
    }

    private class PlatformSource(private val extractor: MediaExtractor) : AudioSource {
        override val trackCount: Int get() = extractor.trackCount
        override fun trackFormat(index: Int): MediaFormat? =
            runCatching { extractor.getTrackFormat(index) }.getOrNull()
        override fun select(index: Int) = extractor.selectTrack(index)
        override fun sampleTimeUs(): Long = extractor.sampleTime
        override fun readSampleData(buffer: ByteBuffer): Int = extractor.readSampleData(buffer, 0)
        override fun advance(): Boolean = extractor.advance()
        override fun close() {
            runCatching { extractor.release() }
        }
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
