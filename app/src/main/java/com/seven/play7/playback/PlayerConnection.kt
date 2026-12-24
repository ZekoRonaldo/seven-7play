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
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controller: MediaController? = null
    private var ticker: Job? = null

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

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
            }.onFailure { e ->
                _state.value = _state.value.copy(connected = false, error = e.message)
            }
        }, ContextCompat.getMainExecutor(context))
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
