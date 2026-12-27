package com.seven.play7.ui.screens

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * The launch tone: a warm C5 that blooms, a fifth and an octave arriving just after it, then
 * a smooth tail. It is synthesised here rather than shipped as a file, so it costs no bytes in
 * the APK, it cannot drift from the numbers below, and it is short by construction.
 *
 * The clip the leopard came in had its own sound. That track was stripped out of the mp4, and
 * this replaces it. The numbers here are the ones the preview file was generated from, so what
 * was approved by ear is what the phone plays.
 */
object LaunchTone {

    private const val SAMPLE_RATE = 44_100
    private const val DURATION_MS = 1150.0
    private const val ATTACK_MS = 90.0
    private const val TAIL_MS = 260.0
    private const val DECAY_MS = 620.0

    /** Frequency, start time in ms, gain. */
    private val notes = arrayOf(
        Triple(523.25, 0.0, 0.16),
        Triple(783.99, 160.0, 0.11),
        Triple(1046.50, 330.0, 0.06),
    )

    /** The whole tone as 16-bit mono PCM, peaking at about -4 dBFS. */
    fun samples(): ShortArray {
        val count = (SAMPLE_RATE * DURATION_MS / 1000.0).toInt()
        val raw = DoubleArray(count)
        var peak = 0.0
        for (i in 0 until count) {
            val t = i * 1000.0 / SAMPLE_RATE
            var value = 0.0
            for ((frequency, start, gain) in notes) {
                val age = t - start
                if (age < 0) continue
                // Raised-cosine attack and an exponential body: a soft bloom, never a click.
                val attack = (min(1.0, age / ATTACK_MS)).let { 0.5 - 0.5 * cos(PI * it) }
                val body = exp(-age / DECAY_MS)
                val phase = 2 * PI * frequency * age / 1000.0
                value += gain * attack * body * (sin(phase) + 0.12 * sin(2 * phase))
            }
            // Guarantee silence at the last sample, so the tone ends rather than cuts.
            val remaining = DURATION_MS - t
            if (remaining < TAIL_MS) {
                value *= 0.5 - 0.5 * cos(PI * max(0.0, remaining) / TAIL_MS)
            }
            raw[i] = value
            peak = max(peak, abs(value))
        }
        val scale = if (peak > 0) 0.62 / peak else 1.0
        return ShortArray(count) { (raw[it] * scale * 32767).toInt().coerceIn(-32768, 32767).toShort() }
    }

    /**
     * Plays the tone once and hands back the track so the caller can cut it short when the
     * intro is skipped. Null when the device refuses to build a track, which is not worth
     * crashing a launch over: the picture plays either way.
     */
    fun play(): AudioTrack? = runCatching {
        val data = samples()
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(SAMPLE_RATE)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        AudioTrack(
            attributes,
            format,
            data.size * 2,
            AudioTrack.MODE_STATIC,
            AudioManager.AUDIO_SESSION_ID_GENERATE,
        ).apply {
            write(data, 0, data.size)
            play()
        }
    }.getOrNull()
}
