package com.seven.play7.playback

import androidx.annotation.OptIn
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

/**
 * The levels the visualiser draws, published from inside the playback pipeline.
 *
 * No microphone and no RECORD_AUDIO: this is a tap on the decoded PCM as it passes through
 * the audio sink on its way to the speaker. It reads the samples, works out a level for each
 * of five bands, and passes every byte through unchanged, so it cannot alter what he hears.
 *
 * The tap writes here; the UI never reads this class directly. It reaches the levels through
 * [PlayerConnection.audioLevels], the same door every other thing about playback uses.
 */
@Singleton
class AudioLevelBus @Inject constructor() {

    private val _levels = MutableStateFlow(FloatArray(BAND_COUNT))
    /** Five band levels, 0 to 1, low to high. All zero when nothing is playing. */
    val levels: StateFlow<FloatArray> = _levels.asStateFlow()

    private val _beat = MutableStateFlow(0f)
    /**
     * How hard the last beat is still ringing, 1 down to 0. This is what makes the visualiser
     * kick on a hit instead of only rising with the level.
     */
    val beat: StateFlow<Float> = _beat.asStateFlow()

    fun publish(values: FloatArray) {
        _levels.value = values
    }

    fun publishBeat(value: Float) {
        _beat.value = value
    }

    /** Called when playback stops, so the surface settles instead of freezing mid-peak. */
    fun rest() {
        _levels.value = FloatArray(BAND_COUNT)
        _beat.value = 0f
    }

    companion object {
        const val BAND_COUNT = 5
    }
}

/**
 * The tap itself. It sits in the audio processor chain before the balance processor, reads
 * each buffer, and forwards it untouched.
 *
 * The band split is three one-pole low passes with subtraction, not an FFT: it costs almost
 * nothing per sample, which matters because this runs on the audio thread, and the visualiser
 * only needs a level per band, not a spectrum.
 */
@OptIn(UnstableApi::class)
class LevelTap(private val bus: AudioLevelBus) : BaseAudioProcessor() {

    private var lowState = 0f
    private var midState = 0f
    private var highState = 0f
    private var channels = 2
    private var sampleRate = 44_100
    private var smoothing = FloatArray(AudioLevelBus.BAND_COUNT)
    private var lastPublishNs = 0L

    // Beat detection. The bass band's own slow average is the reference: when the bass jumps
    // well clear of it, that is a hit. A running average rather than a fixed threshold means a
    // quiet passage still reacts and a loud one does not fire on every buffer.
    private var bassAverage = 0f
    private var lastBeatNs = 0L
    private var beatEnvelope = 0f

    protected override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        channels = inputAudioFormat.channelCount.coerceAtLeast(1)
        sampleRate = inputAudioFormat.sampleRate.coerceAtLeast(8_000)
        lowState = 0f
        midState = 0f
        highState = 0f
        return inputAudioFormat
    }

    protected override fun onFlush() {
        lowState = 0f
        midState = 0f
        highState = 0f
        bassAverage = 0f
        beatEnvelope = 0f
    }

    protected override fun onReset() {
        onFlush()
        smoothing = FloatArray(AudioLevelBus.BAND_COUNT)
        bassAverage = 0f
        beatEnvelope = 0f
        bus.rest()
    }

    // Media3's processor contract here is "consume the input, write the output": the tap
    // forwards every byte it reads, so it cannot change what he hears.
    override fun queueInput(inputBuffer: ByteBuffer) {
        val size = inputBuffer.remaining()
        if (size == 0) return
        val samples = ByteArray(size)
        inputBuffer.get(samples)

        val out = replaceOutputBuffer(size)
        out.put(samples)
        out.flip()

        analyse(samples)
    }

    private fun analyse(bytes: ByteArray) {
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val frames = bytes.size / (2 * channels)
        if (frames <= 0) return

        // Cut-offs as a fraction of the sample rate: roughly 180 Hz, 700 Hz and 3 kHz.
        val aLow = coefficient(180f)
        val aMid = coefficient(700f)
        val aHigh = coefficient(3_000f)

        var e0 = 0f; var e1 = 0f; var e2 = 0f; var e3 = 0f; var e4 = 0f
        for (i in 0 until frames) {
            var mono = 0f
            for (c in 0 until channels) {
                if (buffer.remaining() < 2) break
                // short() reads little-endian and advances by two bytes itself.
                mono += buffer.short.toFloat() / 32_768f
            }
            mono /= channels

            lowState += aLow * (mono - lowState)
            val low = lowState
            val rest = mono - low
            midState += aMid * (rest - midState)
            val lowMid = midState
            val rest2 = rest - lowMid
            highState += aHigh * (rest2 - highState)
            val highMid = highState
            val high = rest2 - highMid

            e0 += low * low
            e1 += lowMid * lowMid
            e2 += highMid * highMid
            e3 += high * high
            e4 += mono * mono
        }

        val n = frames.toFloat()
        val raw = floatArrayOf(
            sqrt(e0 / n) * 6f,
            sqrt(e1 / n) * 9f,
            sqrt(e2 / n) * 14f,
            sqrt(e3 / n) * 22f,
            sqrt(e4 / n) * 5f,
        )

        // Rise fast, fall slowly, so the surface reacts to a hit and then settles instead of
        // flickering. Published at most every 33 ms: the eye cannot use more.
        val now = System.nanoTime()
        // Beat: the bass band against its own recent average, with a refractory gap so one
        // drum hit cannot fire twice.
        val bass = raw[0].coerceIn(0f, 1f)
        if (bass > 0.05f && bass > bassAverage * 1.28f && now - lastBeatNs > 110_000_000L) {
            lastBeatNs = now
            beatEnvelope = 1f
        }
        bassAverage = bassAverage * 0.94f + bass * 0.06f

        for (i in raw.indices) {
            val target = raw[i].coerceIn(0f, 1f)
            val current = smoothing[i]
            smoothing[i] = if (target > current) {
                current + (target - current) * 0.55f
            } else {
                current + (target - current) * 0.12f
            }
        }
        if (now - lastPublishNs >= 33_000_000L) {
            lastPublishNs = now
            bus.publish(smoothing.copyOf())
            // The envelope is published once per frame and decays between frames, so the
            // surface drops back down over roughly a third of a second.
            bus.publishBeat(beatEnvelope)
            beatEnvelope *= 0.82f
        }
    }

    private fun coefficient(hz: Float): Float {
        val dt = 1f / sampleRate
        val rc = 1f / (2f * Math.PI.toFloat() * hz)
        return dt / (rc + dt)
    }
}
