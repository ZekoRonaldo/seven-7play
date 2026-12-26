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
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(UnstableApi::class)
@AndroidEntryPoint
class PlaybackService : MediaSessionService() {

    @Inject lateinit var effects: EffectsController
    @Inject lateinit var levels: AudioLevelBus
    @Inject lateinit var settings: com.seven.play7.data.SettingsRepository
    @Inject lateinit var errors: PlaybackErrors

    private var mediaSession: MediaSession? = null
    private val serviceScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Main.immediate,
    )
    private val balanceProcessor = BalanceAudioProcessor()
    // Built in onCreate, once the bus has been injected into the service.
    private lateinit var levelTap: LevelTap

    override fun onCreate() {
        super.onCreate()
        levelTap = LevelTap(levels)
        effects.setBalanceProcessor(balanceProcessor)
        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: android.content.Context,
                enableOffload: Boolean,
                enableOffloadCustomPlaybackParams: Boolean,
            ): androidx.media3.exoplayer.audio.AudioSink? {
                return DefaultAudioSink.Builder(context)
                    .setAudioProcessorChain(DefaultAudioSink.DefaultAudioProcessorChain(levelTap, balanceProcessor))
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
        })
        effects.attach(player.audioSessionId)
        serviceScope.launch {
            settings.settings.collect { prefs ->
                player.setPauseAtEndOfMediaItems(!prefs.gapless)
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

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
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
