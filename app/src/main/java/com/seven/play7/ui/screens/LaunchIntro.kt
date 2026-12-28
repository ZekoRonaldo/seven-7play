package com.seven.play7.ui.screens

import android.media.AudioManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import com.seven.play7.R
import com.seven.play7.ui.components.AuroraLogo
import com.seven.play7.ui.components.CroppedVideo
import com.seven.play7.ui.theme.AuroraTheme
import kotlinx.coroutines.delay

/**
 * Once per process. A cold start plays the intro; coming back from the background, or
 * rotating the phone, does not.
 */
object LaunchIntroState {
    @Volatile
    var played: Boolean = false
}

/** How long the picture holds before it fades away. Short enough that nobody waits. */
private const val INTRO_HOLD_MS = 2_050L
private const val INTRO_FADE_MS = 420

/**
 * The opening: the leopard clip with its own sound replaced by the launch tone, the mark
 * and the name coming up over it, then a fade into the app.
 *
 * Tapping anywhere skips it, because a launch animation that cannot be dismissed is a
 * screen the user has to wait for. The app is already built behind this layer, so the
 * fade reveals a screen that is ready.
 */
@OptIn(UnstableApi::class)
@Composable
fun LaunchIntro(onDone: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val c = AuroraTheme.colors
    var finished by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf(false) }

    val player = remember {
        // The clip has no audio track, and the tone is a separate AudioTrack, so this player
        // never needs an audio sink at all.
        val selector = DefaultTrackSelector(context).apply {
            parameters = buildUponParameters()
                .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                .build()
        }
        ExoPlayer.Builder(context).setTrackSelector(selector).build().apply {
            setMediaItem(MediaItem.fromUri(RawResourceDataSource.buildRawResourceUri(R.raw.intro_leopard)))
            repeatMode = Player.REPEAT_MODE_OFF
            videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
            // The clip has no audio track at all: it was stripped, and the launch tone below
            // is what plays. The picture is the only thing this player is for.
            volume = 0f
            playWhenReady = true
            prepare()
        }
    }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    // The tone, once. Quiet unless the phone is on its normal ringer: silent and vibrate both
    // mean he does not want a sound out of a launch screen, and a launch screen is not worth
    // breaking that for. The picture plays either way. Media volume is respected by the track
    // itself, since it plays on the music stream.
    val tone = remember {
        val audio = context.getSystemService(AudioManager::class.java)
        if (audio != null && audio.ringerMode == AudioManager.RINGER_MODE_NORMAL) LaunchTone.play() else null
    }
    DisposableEffect(tone) {
        onDispose {
            runCatching { tone?.stop() }
            tone?.release()
        }
    }

    LaunchedEffect(Unit) {
        delay(180)
        shown = true
        delay(INTRO_HOLD_MS - 180)
        finished = true
        delay(INTRO_FADE_MS.toLong())
        onDone()
    }

    val layerAlpha by animateFloatAsState(
        targetValue = if (finished) 0f else 1f,
        animationSpec = tween(INTRO_FADE_MS),
        label = "introFade",
    )
    val markAlpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(650),
        label = "introMark",
    )

    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { alpha = layerAlpha }
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                if (!finished) {
                    finished = true
                    // Skipping the picture skips its sound too.
                    runCatching { tone?.stop() }
                }
            },
    ) {
        CroppedVideo(player = player, modifier = Modifier.fillMaxSize())
        // The clip is bright at the bottom edge, so the mark gets its own fade to navy.
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0.00f to Color.Transparent,
                    0.55f to Color.Transparent,
                    0.78f to c.playerTop.copy(alpha = 0.55f),
                    1.00f to c.playerTop,
                )
            )
        )
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .graphicsLayer { alpha = markAlpha },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AuroraLogo(size = 64.dp)
            Text(
                stringResource(R.string.seven_7play),
                color = Color.White,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(R.string.feel_the_music),
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
