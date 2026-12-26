package com.seven.play7.playback

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.seven.play7.data.Track
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class PlayerUiState(
    val connected: Boolean = false,
    val trackId: Long = -1L,
    val title: String = "",
    val artist: String = "",
    val albumId: Long = -1L,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val queueIds: List<Long> = emptyList(),
    val currentIndex: Int = -1,
    val speed: Float = 1f,
    val error: String? = null,
)

/** The only bridge between the UI and the playback service. */
@Singleton
class PlayerConnection @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: com.seven.play7.data.SettingsRepository,
    private val library: com.seven.play7.data.MediaLibraryRepository,
    // Both owned by the playback service; exposed below so the UI reaches the engine
    // through this connection and nowhere else.
    private val effectsController: EffectsController,
    private val levelBus: AudioLevelBus,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controller: MediaController? = null
    private var ticker: Job? = null
    private var saver: Job? = null
    private var restored = false

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    /** The equaliser and the device effects, read and driven only through this connection. */
    val effects: EffectsHandle = EffectsHandle(effectsController)

    /** Live band levels from the audio pipeline, for the visualiser to draw. */
    val audioLevels: StateFlow<FloatArray> get() = levelBus.levels

    /** How hard the last beat is still ringing, 1 down to 0, from the same tap. */
    val beat: StateFlow<Float> get() = levelBus.beat

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            publish(player)
        }
    }

    fun connect() {
        if (controller != null) return
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            runCatching {
                controller = future.get().also { it.addListener(listener) }
                _state.value = _state.value.copy(connected = true)
                publish(controller!!)
                startTicker()
                restoreLastSession()
                startSessionSaver()
            }.onFailure { e ->
                _state.value = _state.value.copy(connected = false, error = e.message)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    /**
     * Puts back the queue, the track and the position from the last run, prepared
     * but paused, so reopening the app finds what was playing rather than silence.
     */
    private fun restoreLastSession() {
        if (restored) return
        restored = true
        scope.launch {
            val prefs = settings.settings.first()
            if (prefs.lastQueue.isEmpty()) return@launch
            val c = controller() ?: return@launch
            if (c.mediaItemCount > 0) return@launch
            // The library may still be scanning on a cold start.
            val tracks = kotlinx.coroutines.withTimeoutOrNull(10_000) {
                library.tracks.first { it.isNotEmpty() }
            } ?: return@launch
            val byId = tracks.associateBy { it.id }
            val queue = prefs.lastQueue.mapNotNull { byId[it] }
            if (queue.isEmpty()) return@launch
            val start = queue.indexOfFirst { it.id == prefs.lastTrackId }.coerceAtLeast(0)
            c.setMediaItems(queue.map { it.toMediaItem() }, start, prefs.lastPositionMs.coerceAtLeast(0L))
            c.shuffleModeEnabled = prefs.shuffle
            c.repeatMode = prefs.repeatMode
            c.prepare()
        }
    }

    /** Remembers where playback was, every few seconds, so a restart can pick it up. */
    private fun startSessionSaver() {
        if (saver != null) return
        saver = scope.launch {
            while (true) {
                delay(5_000)
                val c = controller() ?: continue
                if (c.mediaItemCount == 0) continue
                val queue = (0 until c.mediaItemCount).mapNotNull { c.getMediaItemAt(it).mediaId.toLongOrNull() }
                runCatching {
                    settings.saveSession(
                        trackId = c.currentMediaItem?.mediaId?.toLongOrNull() ?: -1L,
                        positionMs = c.currentPosition.coerceAtLeast(0L),
                        queue = queue,
                        shuffle = c.shuffleModeEnabled,
                        repeatMode = c.repeatMode,
                    )
                }
            }
        }
    }

    private fun startTicker() {
        if (ticker != null) return
        ticker = scope.launch {
            while (true) {
                controller?.let { publish(it) }
                delay(500)
            }
        }
    }

    private fun publish(p: Player) {
        val queue = ArrayList<Long>(p.mediaItemCount)
        for (i in 0 until p.mediaItemCount) {
            queue += p.getMediaItemAt(i).mediaId.toLongOrNull() ?: -1L
        }
        val meta = p.currentMediaItem?.mediaMetadata
        _state.value = PlayerUiState(
            connected = true,
            trackId = p.currentMediaItem?.mediaId?.toLongOrNull() ?: -1L,
            title = meta?.title?.toString().orEmpty(),
            artist = meta?.artist?.toString().orEmpty(),
            albumId = meta?.extras?.getLong("albumId") ?: -1L,
            isPlaying = p.isPlaying,
            positionMs = p.currentPosition.coerceAtLeast(0L),
            durationMs = p.duration.takeIf { it > 0 } ?: 0L,
            shuffle = p.shuffleModeEnabled,
            repeatMode = p.repeatMode,
            queueIds = queue,
            currentIndex = p.currentMediaItemIndex,
            speed = p.playbackParameters.speed,
        )
    }

    private fun controller(): MediaController? = controller

    fun playQueue(tracks: List<Track>, startIndex: Int, shuffle: Boolean = false) {
        val c = controller() ?: return
        val items = tracks.map { it.toMediaItem() }
        c.setMediaItems(items, startIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0)), 0L)
        c.shuffleModeEnabled = shuffle
        c.prepare()
        c.play()
    }

    fun playNext(track: Track) {
        val c = controller() ?: return
        c.addMediaItem(c.currentMediaItemIndex + 1, track.toMediaItem())
    }

    fun addToQueue(track: Track) {
        val c = controller() ?: return
        c.addMediaItem(track.toMediaItem())
    }

    fun removeFromQueue(index: Int) {
        controller()?.removeMediaItem(index)
    }

    fun moveInQueue(from: Int, to: Int) {
        controller()?.moveMediaItem(from, to)
    }

    fun clearQueue() {
        controller()?.clearMediaItems()
    }

    fun play() {
        controller()?.play()
    }

    fun pause() {
        controller()?.pause()
    }

    fun toggle() {
        val c = controller() ?: return
        if (c.isPlaying) c.pause() else c.play()
    }

    fun next() {
        controller()?.seekToNextMediaItem()
    }

    fun previous() {
        val c = controller() ?: return
        if (c.currentPosition > 3_000) c.seekTo(0) else c.seekToPreviousMediaItem()
    }

    fun seekTo(ms: Long) {
        controller()?.seekTo(ms)
    }

    fun seekToIndex(index: Int) {
        controller()?.seekTo(index, 0L)
    }

    fun setShuffle(enabled: Boolean) {
        controller()?.shuffleModeEnabled = enabled
    }

    fun setRepeat(mode: Int) {
        controller()?.repeatMode = mode
    }

    fun setSpeed(speed: Float) {
        controller()?.setPlaybackSpeed(speed)
    }

    fun stop() {
        controller()?.stop()
    }

    private fun Track.toMediaItem(): MediaItem = MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(displayArtist)
                .setAlbumTitle(displayAlbum)
                .setArtworkUri(artworkUri)
                .setIsBrowsable(false)
                .setIsPlayable(true)
                .setExtras(android.os.Bundle().apply { putLong("albumId", albumId) })
                .build()
        )
        .build()
}
