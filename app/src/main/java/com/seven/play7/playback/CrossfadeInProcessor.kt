package com.seven.play7.playback

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * The incoming half of a crossfade: the first few seconds of the next track rise from silence
 * while the outgoing track's tail fades out in [CrossfadeTail].
 *
 * It sits in the player's own processor chain, so what it changes is the gain of the audio on
 * its way to the speaker and nothing else: no samples are dropped, the track is not delayed,
 * and the equaliser, the visualiser tap and the balance control all still see the audio after
 * it. Once the ramp is done it passes everything through untouched, so a normal track played
 * after a crossfade is bit for bit what it was.
 */
@OptIn(UnstableApi::class)
class CrossfadeInProcessor : BaseAudioProcessor() {

    private var remainingFrames = 0L
    private var totalFrames = 0L
    private var channels = 2
    private var shortSamples = true

    /** True while the ramp is running. */
    val isFading: Boolean get() = remainingFrames > 0L

    /**
     * Starts a ramp of [durationMs] at [sampleRate]. Called when a crossfade begins, which is
     * also when the next track starts, so the ramp lands on that track's opening.
     */
    fun arm(durationMs: Long, sampleRate: Int) {
        val rate = if (sampleRate > 0) sampleRate else 44_100
        totalFrames = (rate.toLong() * durationMs / 1000L).coerceAtLeast(1L)
        remainingFrames = totalFrames
    }

    fun disarm() {
        remainingFrames = 0L
        totalFrames = 0L
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        channels = inputAudioFormat.channelCount.coerceAtLeast(1)
        shortSamples = inputAudioFormat.encoding == C.ENCODING_PCM_16BIT
        return inputAudioFormat
    }

    override fun onFlush() {
        remainingFrames = 0L
        totalFrames = 0L
    }

    override fun onReset() {
        onFlush()
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val size = inputBuffer.remaining()
        if (size == 0) return
        val bytes = ByteArray(size)
        inputBuffer.get(bytes)

        if (remainingFrames > 0L && shortSamples) {
            val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            val frames = size / (2 * channels)
            var frame = 0
            while (frame < frames && remainingFrames > 0L) {
                val gain = if (totalFrames <= 0L) {
                    1f
                } else {
                    ((totalFrames - remainingFrames).toFloat() / totalFrames.toFloat()).coerceIn(0f, 1f)
                }
                for (c in 0 until channels) {
                    if (buffer.remaining() < 2) break
                    val index = buffer.position()
                    val sample = buffer.short.toInt()
                    buffer.putShort(index, (sample * gain).toInt().toShort())
                }
                remainingFrames--
                frame++
            }
        }

        val out = replaceOutputBuffer(size)
        out.put(bytes)
        out.flip()
    }
}
