package com.seven.play7.playback

import android.app.PendingIntent
import android.content.Intent
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.seven.play7.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(UnstableApi::class)
@AndroidEntryPoint
class PlaybackService : MediaSessionService() {

    @Inject lateinit var effects: EffectsController
    @Inject lateinit var levels: AudioLevelBus
    @Inject lateinit var settings: com.seven.play7.data.SettingsRepository
    @Inject lateinit var errors: PlaybackErrors
    // The sleep timer, so a crossfade never steps on "stop at the end of this track".
    @Inject lateinit var sleep: SleepTimerController

    private var mediaSession: MediaSession? = null
    private val serviceScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Main.immediate,
    )
    private val balanceProcessor = BalanceAudioProcessor()
    // Built in onCreate, once the bus has been injected into the service.
    private lateinit var levelTap: LevelTap
    // The two halves of a crossfade: the ramp on the incoming track, and the outgoing tail
    // played from its own decoder because one player cannot sound two tracks at once.
    private lateinit var fadeIn: CrossfadeInProcessor
    private lateinit var crossfadeTail: CrossfadeTail
    private var crossfadeMs = 0L
    @Volatile private var tailRunning = false
    // The effects settings as stored, so they can be put back on a session that arrives later.
    private var effectsPrefs: com.seven.play7.data.AppSettings? = null

    override fun onCreate() {
        super.onCreate()
        levelTap = LevelTap(levels)
        fadeIn = CrossfadeInProcessor()
        crossfadeTail = CrossfadeTail(this)
        effects.setBalanceProcessor(balanceProcessor)
        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: android.content.Context,
                enableOffload: Boolean,
                enableOffloadCustomPlaybackParams: Boolean,
            ): androidx.media3.exoplayer.audio.AudioSink? {
                return DefaultAudioSink.Builder(context)
                    .setAudioProcessorChain(
                        DefaultAudioSink.DefaultAudioProcessorChain(fadeIn, levelTap, balanceProcessor)
                    )
                    .build()
            }
        }
        val player = ExoPlayer.Builder(this, renderersFactory)
            .setTrackSelector(DefaultTrackSelector(this))
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            // Gapless: ExoPlayer joins tracks seamlessly unless it is told to pause at
            // the end of each item, so the setting maps onto exactly that. Start from
            // the setting's default and let the collector below apply the user's choice.
            .setPauseAtEndOfMediaItems(false)
            .build()
        // A file that is damaged, gone, or in a format the phone cannot decode used
        // to leave the player sitting there with nothing said. Now it says so.
        player.addListener(object : androidx.media3.common.Player.Listener {
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                val title = player.currentMediaItem?.mediaMetadata?.title?.toString().orEmpty()
                errors.cannotPlay(title.ifBlank { "this track" })
            }

            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                // The player has no audio session until its sink is created, which is when
                // playback starts. This is the callback that says it exists now, and it fires
                // again if the session is rebuilt, so the effects are always built on the
                // session the sound is actually going through.
                effects.attach(audioSessionId)
                applyEffectsSettings()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                // A crossfade that is half way through follows the transport: pausing the app
                // pauses both halves, not just the one the player knows about.
                if (!tailRunning) return
                if (isPlaying) crossfadeTail.resume() else crossfadeTail.pause()
            }

            override fun onPositionDiscontinuity(
                oldPosition: androidx.media3.common.Player.PositionInfo,
                newPosition: androidx.media3.common.Player.PositionInfo,
                reason: Int,
            ) {
                // He jumped somewhere else, so the tail no longer belongs to what is playing.
                if (reason == androidx.media3.common.Player.DISCONTINUITY_REASON_SEEK && tailRunning) {
                    crossfadeTail.stop()
                    fadeIn.disarm()
                    tailRunning = false
                }
            }
        })
        effects.attach(player.audioSessionId)
        serviceScope.launch {
            settings.settings.collect { prefs ->
                effectsPrefs = prefs
                player.setPauseAtEndOfMediaItems(!prefs.gapless)
                applyEffectsSettings()
                crossfadeMs = prefs.crossfadeSeconds * 1000L
                if (crossfadeMs == 0L) {
                    // Off is off: nothing is armed and nothing is left playing.
                    fadeIn.disarm()
                    crossfadeTail.stop()
                    tailRunning = false
                }
            }
        }
        // The crossfade check. It looks every 150 ms at how much of the track is left, which is
        // far cheaper than it sounds and never sits on the playback path.
        serviceScope.launch {
            while (true) {
                delay(150L)
                runCatching { maybeCrossfade(player) }
            }
        }
        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(
                PendingIntent.getActivity(
                    this,
                    0,
                    Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                )
            )
            .build()
    }

    /**
     * Pushes what he chose in the equaliser and the effects screens onto the live effects.
     *
     * Without this the screens only ever changed the effect objects that existed while they were
     * open, and a restart handed him a flat equaliser with his settings still stored.
     */
    private fun applyEffectsSettings() {
        val prefs = effectsPrefs ?: return
        effects.applyPreferences(
            enabled = prefs.eqEnabled,
            preset = prefs.eqPreset,
            levels = prefs.eqBands,
            preamp = prefs.preamp,
            bass = prefs.bassBoost,
            virtualizerOn = prefs.virtualizer,
            loudnessOn = prefs.loudnessEnhancer,
            balance = prefs.balance,
        )
    }

    /**
     * Starts a crossfade when the current track has [crossfadeMs] left.
     *
     * The outgoing tail is started first, and the player only advances once that tail is
     * actually sounding. If it cannot start, nothing happens and the track ends the way it
     * always does, which is why a file the phone cannot decode never breaks the ending.
     */
    private fun maybeCrossfade(player: ExoPlayer) {
        val duration = player.duration
        val position = player.currentPosition
        val go = CrossfadePlan.shouldStart(
            playing = player.isPlaying,
            positionMs = position,
            durationMs = duration,
            crossfadeMs = crossfadeMs,
            hasNextTrack = player.hasNextMediaItem(),
            repeatOne = player.repeatMode == androidx.media3.common.Player.REPEAT_MODE_ONE,
            endOfTrackTimer = sleep.state.value.mode == SleepTimerMode.END_OF_TRACK,
            tailRunning = tailRunning,
        )
        if (!go) return
        val uri = player.currentMediaItem?.localConfiguration?.uri ?: return
        val sampleRate = player.audioFormat?.sampleRate?.takeIf { it > 0 } ?: 44_100
        tailRunning = true
        crossfadeTail.start(
            uri = uri,
            fromMs = position,
            lengthMs = crossfadeMs,
            onStarted = {
                serviceScope.launch {
                    fadeIn.arm(crossfadeMs, sampleRate)
                    player.seekToNextMediaItem()
                }
            },
            onFinished = { tailRunning = false },
        )
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        crossfadeTail.stop()
        fadeIn.disarm()
        serviceScope.cancel()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        effects.release()
        super.onDestroy()
    }
}
