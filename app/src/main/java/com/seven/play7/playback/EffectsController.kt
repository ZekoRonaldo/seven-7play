package com.seven.play7.playback

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Owns the device audio effects for the player's audio session. Created and driven from the
 * playback service so the effects live exactly as long as playback does.
 */
@OptIn(UnstableApi::class)
@Singleton
class EffectsController @Inject constructor() {

    data class Band(val index: Int, val centerHz: Int, val minLevel: Short, val maxLevel: Short)

    data class State(
        val attached: Boolean = false,
        // True once we have actually tried to build the effects on a real audio session. It is
        // what separates "nothing is playing yet" from "this phone will not give us an
        // equalizer", and the screens word themselves from it instead of blaming the device for
        // our own timing.
        val attempted: Boolean = false,
        val enabled: Boolean = false,
        val preset: String = "Custom",
        val bands: List<Band> = emptyList(),
        val levels: List<Int> = emptyList(),
        val preamp: Int = 0,
        val bassBoost: Int = 0,
        val bassSupported: Boolean = false,
        val virtualizerSupported: Boolean = false,
        val virtualizerOn: Boolean = false,
        val loudnessSupported: Boolean = false,
        val loudnessOn: Boolean = false,
        val balance: Float = 0f,
        val presets: List<String> = emptyList(),
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudness: LoudnessEnhancer? = null
    private var balanceProcessor: BalanceAudioProcessor? = null
    private var sessionId: Int = 0

    fun setBalanceProcessor(processor: BalanceAudioProcessor) {
        balanceProcessor = processor
    }

    /**
     * Builds the effects on a real audio session.
     *
     * The player has no session until its audio sink is created, which happens when playback
     * starts, so this is called from the player's own session-changed callback rather than once
     * at service creation. Called with an unset session it does nothing and leaves [State.attempted]
     * alone, which is how the screens know to say "start a track" instead of "this device cannot".
     */
    fun attach(audioSessionId: Int) {
        if (audioSessionId == 0 || audioSessionId == sessionId) return
        val previous = _state.value
        releaseEffects()
        sessionId = audioSessionId
        var built = false
        // Every call into the device's effect stack is guarded, including the ones that only
        // read it back. A half-working stack that throws on a getter must not take the attach
        // down with it, or the screens lose the honest "we tried and it failed" state.
        val bands = runCatching {
            equalizer = Equalizer(0, audioSessionId).apply { enabled = false }
            built = true
            bassBoost = runCatching { BassBoost(0, audioSessionId) }.getOrNull()
            virtualizer = runCatching { Virtualizer(0, audioSessionId) }.getOrNull()
            loudness = runCatching { LoudnessEnhancer(audioSessionId) }.getOrNull()
            val e = equalizer ?: return@runCatching emptyList<Band>()
            (0 until e.numberOfBands).map { i ->
                val range = e.bandLevelRange
                Band(i, e.getCenterFreq(i.toShort()) / 1000, range[0], range[1])
            }
        }.getOrDefault(emptyList())
        val eq = equalizer
        val presets = runCatching {
            val e = eq ?: return@runCatching emptyList<String>()
            (0 until e.numberOfPresets).map { i -> e.getPresetName(i.toShort()) }
        }.getOrDefault(emptyList())
        _state.value = State(
            attached = eq != null,
            attempted = true,
            bands = bands,
            levels = bands.map { 0 },
            presets = presets,
            bassSupported = runCatching { bassBoost?.strengthSupported == true }.getOrDefault(false),
            virtualizerSupported = runCatching { virtualizer?.strengthSupported == true }.getOrDefault(false),
            loudnessSupported = loudness != null,
            balance = previous.balance,
            preamp = previous.preamp,
        )
        // Whatever he had set is put back on the new effects, so a session that arrives late or
        // changes does not quietly hand him a flat equalizer.
        restore(previous)
        if (!built) {
            // The device really did refuse the effect: leave the state honest about that.
            _state.value = _state.value.copy(attached = false, attempted = true)
        }
    }

    /**
     * Puts a set of settings onto the live effects. Called when the settings are loaded at
     * startup, and again after every attach, so what he chose survives a restart and a session
     * change.
     */
    fun restore(from: State) {
        val eq = equalizer ?: return
        runCatching { eq.enabled = from.enabled }
        if (from.levels.isNotEmpty()) {
            from.levels.forEachIndexed { index, level ->
                if (index < eq.numberOfBands) runCatching { eq.setBandLevel(index.toShort(), level.toShort()) }
            }
        }
        runCatching { bassBoost?.setStrength(from.bassBoost.toShort()) }
        runCatching { virtualizer?.enabled = from.virtualizerOn }
        runCatching { loudness?.enabled = from.loudnessOn }
        _state.value = _state.value.copy(
            enabled = from.enabled,
            levels = if (from.levels.size == _state.value.bands.size) from.levels else _state.value.levels,
            preset = from.preset,
            bassBoost = from.bassBoost,
            virtualizerOn = from.virtualizerOn,
            loudnessOn = from.loudnessOn,
        )
    }

    /** The effects settings as the service reads them back from storage at startup. */
    fun applyPreferences(
        enabled: Boolean,
        preset: String,
        levels: List<Int>,
        preamp: Int,
        bass: Int,
        virtualizerOn: Boolean,
        loudnessOn: Boolean,
        balance: Float,
    ) {
        val wanted = _state.value.copy(
            enabled = enabled,
            preset = preset,
            levels = levels,
            preamp = preamp,
            bassBoost = bass,
            virtualizerOn = virtualizerOn,
            loudnessOn = loudnessOn,
            balance = balance,
        )
        _state.value = wanted
        balanceProcessor?.balance = balance
        restore(wanted)
    }

    fun setEnabled(enabled: Boolean) {
        runCatching { equalizer?.enabled = enabled }
        _state.value = _state.value.copy(enabled = enabled)
    }

    fun setBand(index: Int, level: Int) {
        val eq = equalizer ?: return
        runCatching { eq.setBandLevel(index.toShort(), level.toShort()) }
        val levels = _state.value.levels.toMutableList()
        if (index in levels.indices) {
            levels[index] = level
            _state.value = _state.value.copy(levels = levels, preset = "Custom")
        }
    }

    fun setLevels(levels: List<Int>, preset: String = "Custom") {
        val eq = equalizer ?: return
        levels.forEachIndexed { index, level -> runCatching { eq.setBandLevel(index.toShort(), level.toShort()) } }
        _state.value = _state.value.copy(levels = levels, preset = preset)
    }

    fun applyPreset(name: String) {
        val eq = equalizer ?: return
        val index = _state.value.presets.indexOf(name)
        if (index >= 0) {
            runCatching {
                eq.usePreset(index.toShort())
                val levels = (0 until eq.numberOfBands).map { eq.getBandLevel(it.toShort()).toInt() }
                _state.value = _state.value.copy(levels = levels, preset = name)
            }
        }
    }

    fun setBass(strength: Int) {
        runCatching { bassBoost?.setStrength(strength.toShort()) }
        _state.value = _state.value.copy(bassBoost = strength)
    }

    fun setVirtualizer(on: Boolean) {
        runCatching { virtualizer?.enabled = on }
        _state.value = _state.value.copy(virtualizerOn = on)
    }

    fun setLoudness(on: Boolean) {
        runCatching { loudness?.enabled = on }
        _state.value = _state.value.copy(loudnessOn = on)
    }

    fun setBalance(balance: Float) {
        balanceProcessor?.balance = balance
        _state.value = _state.value.copy(balance = balance)
    }

    fun setPreamp(value: Int) {
        _state.value = _state.value.copy(preamp = value)
    }

    fun release() {
        releaseEffects()
        balanceProcessor = null
        _state.value = State()
    }

    private fun releaseEffects() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        runCatching { loudness?.release() }
        equalizer = null
        bassBoost = null
        virtualizer = null
        loudness = null
        sessionId = 0
    }
}
