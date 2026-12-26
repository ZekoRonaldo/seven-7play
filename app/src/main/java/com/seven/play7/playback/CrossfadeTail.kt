package com.seven.play7.playback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri

/**
 * The outgoing half of a crossfade.
 *
 * ExoPlayer sounds one track at a time, so a real crossfade cannot come from it alone: at the
 * fade point the next track starts in the player while this class plays the last few seconds of
 * the track that is leaving, from its own decoder, through its own short audio output. Both are
 * audible at once and neither is cut short, which is what makes it a crossfade rather than a
 * volume ramp that eats the ending.
 *
 * It is deliberately small and disposable: at most twelve seconds of audio, one thread, and it
 * releases everything when it ends. The tail does not pass through the equaliser, which is the
 * cost of keeping the player itself untouched; he accepted that.
 *
 * If anything here fails - a file the phone cannot decode, a decoder that will not start - the
 * fade simply does not happen: [onStarted] is never called, the player is never advanced early,
 * and the track ends the way it always does.
 */
class CrossfadeTail(private val context: Context) {

    private var thread: Thread? = null
    private var output: AudioTrack? = null

    @Volatile private var stopped = false
    @Volatile private var paused = false

    /**
     * Starts playing [uri] from [fromMs] for about [lengthMs], fading out across that time.
     *
     * [onStarted] runs once audio is actually coming out, on the tail's own thread, and is the
     * signal to start the next track in the player. It is never called if the tail could not
     * start, so a failure leaves the normal end of track alone. [onFinished] always runs, so the
     * service can let the next fade happen.
     */
    fun start(uri: Uri, fromMs: Long, lengthMs: Long, onStarted: () -> Unit, onFinished: () -> Unit) {
        stop()
        stopped = false
        paused = false
        val length = lengthMs.coerceIn(500L, 12_000L)

        val body = Runnable {
            var extractorRef: MediaExtractor? = null
            var codecRef: MediaCodec? = null
            var outputRef: AudioTrack? = null
            try {
                val extractor = MediaExtractor()
                extractorRef = extractor
                extractor.setDataSource(context, uri, null)

                var index = -1
                var format: MediaFormat? = null
                for (i in 0 until extractor.trackCount) {
                    val candidate = extractor.getTrackFormat(i)
                    if (candidate.getString(MediaFormat.KEY_MIME).orEmpty().startsWith("audio/")) {
                        index = i
                        format = candidate
                        break
                    }
                }
                val chosen = format ?: return@Runnable
                if (index < 0) return@Runnable
                extractor.selectTrack(index)
                // Seek to the frame before the fade point; anything decoded before the fade
                // point itself is dropped below, so the tail starts where the track was.
                extractor.seekTo((fromMs * 1000L).coerceAtLeast(0L), MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

                val mime = chosen.getString(MediaFormat.KEY_MIME) ?: return@Runnable
                val decoder = MediaCodec.createDecoderByType(mime)
                codecRef = decoder
                decoder.configure(chosen, null, null, 0)
                decoder.start()

                val sampleRate = if (chosen.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                    chosen.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                } else {
                    44_100
                }
                val channels = if (chosen.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                    chosen.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceIn(1, 2)
                } else {
                    2
                }
                val mask = if (channels == 1) AudioFormat.CHANNEL_OUT_MONO else AudioFormat.CHANNEL_OUT_STEREO
                val minBuffer = AudioTrack.getMinBufferSize(sampleRate, mask, AudioFormat.ENCODING_PCM_16BIT)
                val bufferBytes = if (minBuffer > 0) minBuffer * 2 else sampleRate * channels

                val sink = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(mask)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(bufferBytes.coerceAtLeast(4096))
                    .build()
                outputRef = sink
                output = sink
                if (sink.state != AudioTrack.STATE_INITIALIZED) return@Runnable
                sink.setVolume(1f)
                sink.play()
                // From here the tail is really sounding, so the next track may start.
                onStarted()

                val info = MediaCodec.BufferInfo()
                val bytesPerSecond = sampleRate.toLong() * channels * 2L
                val limitBytes = bytesPerSecond * length / 1000L
                val startUs = fromMs * 1000L
                var inputDone = false
                var outputDone = false
                var written = 0L
                var guard = 0

                while (!outputDone && !stopped && written < limitBytes && guard++ < 400_000) {
                    if (paused) {
                        Thread.sleep(12L)
                        continue
                    }
                    if (!inputDone) {
                        val inIndex = decoder.dequeueInputBuffer(5_000L)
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
                    val outIndex = decoder.dequeueOutputBuffer(info, 5_000L)
                    if (outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        // Only 16-bit output can be written straight to the track. Anything
                        // else and the fade gives up quietly rather than playing noise.
                        val pcm = if (decoder.outputFormat.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                            decoder.outputFormat.getInteger(MediaFormat.KEY_PCM_ENCODING)
                        } else {
                            AudioFormat.ENCODING_PCM_16BIT
                        }
                        if (pcm != AudioFormat.ENCODING_PCM_16BIT) return@Runnable
                    }
                    if (outIndex >= 0) {
                        if (info.size > 0 && info.presentationTimeUs >= startUs - 20_000L) {
                            val pcm = decoder.getOutputBuffer(outIndex)
                            if (pcm != null) {
                                pcm.position(info.offset)
                                pcm.limit(info.offset + info.size)
                                val bytes = ByteArray(pcm.remaining())
                                pcm.get(bytes)
                                var offset = 0
                                while (offset < bytes.size && !stopped && written < limitBytes) {
                                    val wrote = sink.write(bytes, offset, bytes.size - offset)
                                    if (wrote < 0) {
                                        stopped = true
                                        break
                                    }
                                    offset += wrote
                                    written += wrote
                                    // The fade itself: full at the start of the tail, silent at
                                    // the end of it, stepped as the audio is written.
                                    val elapsed = written * 1000L / bytesPerSecond
                                    sink.setVolume((1f - elapsed.toFloat() / length.toFloat()).coerceIn(0f, 1f))
                                }
                            }
                        }
                        decoder.releaseOutputBuffer(outIndex, false)
                        if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                    }
                }
                // Let what is already queued drain, so the last of the fade is heard.
                if (!stopped) {
                    val deadline = System.currentTimeMillis() + 400L
                    while (System.currentTimeMillis() < deadline) Thread.sleep(20L)
                }
            } catch (_: Throwable) {
                // A tail that will not play is not an error worth showing: the track simply
                // ends the way it always does.
            } finally {
                runCatching { outputRef?.pause() }
                runCatching { outputRef?.flush() }
                runCatching { outputRef?.release() }
                output = null
                runCatching { codecRef?.stop() }
                runCatching { codecRef?.release() }
                runCatching { extractorRef?.release() }
                onFinished()
            }
        }

        thread = Thread(body, "seven-crossfade-tail").also {
            it.isDaemon = true
            it.start()
        }
    }

    fun pause() {
        paused = true
        runCatching { output?.pause() }
    }

    fun resume() {
        paused = false
        runCatching { output?.play() }
    }

    fun stop() {
        stopped = true
        paused = false
        runCatching { output?.pause() }
        thread?.let { runCatching { it.join(400L) } }
        thread = null
    }
}
