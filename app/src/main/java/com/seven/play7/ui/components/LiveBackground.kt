package com.seven.play7.ui.components

import android.content.Context
import androidx.annotation.OptIn
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import com.seven.play7.R
import com.seven.play7.ui.theme.AuroraTheme

/**
 * What plays behind the artwork on Now Playing.
 *
 * The eagle ships inside the app as a raw resource, so the screen works with no file on the
 * phone and no permission. The other option is a clip the user picks with the system file
 * picker; it is held as a document URI with a persisted read grant, so it survives a reboot
 * and the app never needs storage permission for it.
 *
 * The stored form is a plain string, because that is what DataStore holds: "off", "eagle",
 * or "picked:<uri>".
 */
sealed class LiveBackground {
    data object Off : LiveBackground()
    data object Eagle : LiveBackground()
    data class Picked(val uri: String) : LiveBackground()

    val stored: String
        get() = when (this) {
            Off -> OFF
            Eagle -> EAGLE
            is Picked -> PICKED_PREFIX + uri
        }

    /** Nothing to draw: the screen keeps the gradient it has always had. */
    val isOff: Boolean get() = this is Off

    @get:StringRes
    val labelRes: Int
        get() = when (this) {
            Off -> R.string.off
            Eagle -> R.string.live_background_eagle
            is Picked -> R.string.live_background_picked
        }

    /** The clip to play, or null when this is Off or the picked file is gone. */
    @OptIn(UnstableApi::class)
    fun mediaItem(context: Context): MediaItem? = when (this) {
        Off -> null
        Eagle -> MediaItem.fromUri(RawResourceDataSource.buildRawResourceUri(R.raw.live_eagle))
        is Picked -> MediaItem.fromUri(uri)
    }

    /** The file name of a picked clip, for the rows that show what is chosen. */
    val pickedFileName: String?
        get() = (this as? Picked)?.uri?.substringAfterLast('/')?.let { name ->
            runCatching { java.net.URLDecoder.decode(name, "UTF-8") }.getOrDefault(name)
        }

    companion object {
        const val OFF = "off"
        const val EAGLE = "eagle"
        const val PICKED_PREFIX = "picked:"

        /** On unless he turns it off. */
        val DEFAULT: LiveBackground = Eagle

        fun parse(value: String?): LiveBackground = when {
            // Nothing stored yet is not the same as switched off: the eagle is what he gets
            // until he chooses otherwise.
            value == null -> DEFAULT
            value == OFF -> Off
            value == EAGLE -> Eagle
            value != null && value.startsWith(PICKED_PREFIX) && value.length > PICKED_PREFIX.length ->
                Picked(value.removePrefix(PICKED_PREFIX))
            else -> Off
        }

        /** The rows the picker offers, in the order it draws them. */
        val choices: List<LiveBackground> = listOf(Off, Eagle)
    }
}

/**
 * The scrim the moving background sits under.
 *
 * The clip is dimmed twice: a flat wash over the whole frame, then this gradient, which is
 * light at the top so the picture reads and heavy from the title down so white text keeps
 * its contrast over the brightest parts of a clip. It reaches solid just above the
 * visualiser, so the wave sits on the same navy it always has.
 */
@Composable
fun liveBackgroundScrim(): Brush {
    val c = AuroraTheme.colors
    return Brush.verticalGradient(
        0.00f to c.playerTop.copy(alpha = 0.10f),
        0.22f to c.playerTop.copy(alpha = 0.18f),
        0.32f to c.playerTop.copy(alpha = 0.45f),
        0.44f to c.playerTop.copy(alpha = 0.58f),
        0.52f to c.playerTop.copy(alpha = 0.84f),
        0.545f to c.playerTop.copy(alpha = 0.97f),
        0.556f to c.playerTop.copy(alpha = 1f),
        1.00f to c.playerTop.copy(alpha = 1f),
    )
}

/**
 * Whether the clip should be decoding right now.
 *
 * Three things are true at once when it should: the screen is on, the app is in front, and
 * either the music is playing or the clip has not drawn its first frame yet. That last clause
 * is the only reason a paused song shows the clip at all: one frame is decoded so the surface
 * is not an empty rectangle, and then it stops. Nothing else makes it run.
 */
internal fun shouldPlayBackground(onScreen: Boolean, playing: Boolean, rendered: Boolean): Boolean =
    onScreen && (playing || !rendered)

/** The flat dim that sits between the clip and the scrim. */
val LiveBackgroundDim = Color.Black.copy(alpha = 0.25f)

/**
 * The clip itself, looping behind the screen.
 *
 * It is paused when the music is paused and when the screen goes off, because a moving
 * background behind a paused song is battery spent on nothing. A paused player keeps its
 * last frame on the surface, so the picture freezes rather than disappearing.
 *
 * The layer fades in on its first rendered frame, so a slow first decode shows the plain
 * gradient instead of a black rectangle, and a clip that cannot be read (a picked file that
 * was deleted) simply never appears.
 */
@OptIn(UnstableApi::class)
@Composable
fun LiveBackgroundLayer(
    background: LiveBackground,
    playing: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mediaItem = remember(background) { background.mediaItem(context) }
    if (mediaItem == null) return

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var onScreen by remember { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) }
    var rendered by remember(mediaItem) { mutableStateOf(false) }

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> onScreen = true
                Lifecycle.Event.ON_STOP -> onScreen = false
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    val player = remember(mediaItem) {
        // Audio is disabled at the selector, not just muted with volume = 0: a muted player
        // still opens an audio sink and holds an audio output for a clip that has no sound to
        // give. That is work done in the same instant the playback service is starting, on the
        // tap that opens this screen, and it is work with nothing to show for it.
        val selector = DefaultTrackSelector(context).apply {
            parameters = buildUponParameters()
                .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                .build()
        }
        ExoPlayer.Builder(context).setTrackSelector(selector).build().apply {
            setMediaItem(mediaItem)
            volume = 0f
            repeatMode = Player.REPEAT_MODE_ONE
            videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
            prepare()
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                rendered = true
            }

            override fun onPlayerError(error: PlaybackException) {
                rendered = false
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    // Play long enough to put a frame on the surface even when the song starts paused,
    // then follow the music. Off screen means stopped, not just hidden.
    LaunchedEffect(playing, onScreen, rendered) {
        player.playWhenReady = shouldPlayBackground(onScreen = onScreen, playing = playing, rendered = rendered)
    }

    val alpha by animateFloatAsState(
        targetValue = if (rendered) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "liveBackgroundFade",
    )

    // Cover, not fit: the clip fills the screen and is cropped, the way the album art
    // already is, so there is never a letterbox bar.
    CroppedVideo(
        player = player,
        modifier = modifier.fillMaxSize().graphicsLayer { this.alpha = alpha },
    )
}

/**
 * The Live background picker: Off, the two clips that ship with the app, and the phone's
 * own file picker. Drawn in the same language as the visualiser sheet.
 */
@Composable
fun LiveBackgroundSheet(
    selected: LiveBackground,
    onSelect: (LiveBackground) -> Unit,
    onPickFromPhone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = AuroraTheme.colors
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val rows = LiveBackground.choices + listOf(LiveBackground.Picked(""))
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(c.playerTop, c.playerBottom)))
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.fillMaxWidth().height(4.dp).padding(horizontal = 120.dp)
                .background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(2.dp)),
        )
        Text(
            stringResource(R.string.live_background),
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        rows.forEach { row ->
            val pickedRow = row is LiveBackground.Picked
            val isSelected = if (pickedRow) selected is LiveBackground.Picked else selected.stored == row.stored
            val title = if (pickedRow) stringResource(R.string.live_background_pick) else stringResource(row.labelRes)
            val description = when {
                pickedRow -> selected.pickedFileName
                    ?.let { stringResource(R.string.live_background_picked_file, it) }
                    ?: stringResource(R.string.live_background_pick_desc)
                row is LiveBackground.Off -> stringResource(R.string.live_background_off_desc)
                else -> stringResource(R.string.live_background_eagle_desc)
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isSelected) Color.White.copy(alpha = 0.10f) else Color.Transparent)
                    .border(
                        1.dp,
                        if (isSelected) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.10f),
                        RoundedCornerShape(18.dp),
                    )
                    .clickable { if (pickedRow) onPickFromPhone() else onSelect(row) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            title,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (row is LiveBackground.Eagle) {
                            Box(
                                Modifier.padding(start = 8.dp).clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF5838FD)).padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    stringResource(R.string.default_label),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                    Text(
                        description,
                        color = Color.White.copy(alpha = 0.65f),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Text(
                    if (isSelected) stringResource(R.string.selected) else stringResource(R.string.use),
                    color = if (isSelected) Color(0xFF9B8BFF) else Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Box(Modifier.height(8.dp))
    }
}
