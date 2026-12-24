package com.seven.play7.playback

import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer

/**
 * Left/right channel balance for the player. 0 is centred, -1 is full left, +1 is full right.
 * Applied in the audio sink so it affects every format the device can decode.
 */
@OptIn(UnstableApi::class)
class BalanceAudioProcessor : BaseAudioProcessor() {

    @Volatile
    var balance: Float = 0f

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        return if (inputAudioFormat.channelCount == 2) inputAudioFormat else AudioProcessor.AudioFormat.NOT_SET
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        val output = replaceOutputBuffer(remaining)
        val leftGain = if (balance <= 0f) 1f else 1f - balance
        val rightGain = if (balance >= 0f) 1f else 1f + balance
        while (inputBuffer.remaining() >= 4) {
            val left = inputBuffer.short
            val right = inputBuffer.short
            output.putShort((left * leftGain).toInt().toShort())
            output.putShort((right * rightGain).toInt().toShort())
        }
        while (inputBuffer.hasRemaining()) output.put(inputBuffer.get())
        output.flip()
    }
}
