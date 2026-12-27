package com.seven.play7.ui.components

import android.content.Context
import android.graphics.Matrix
import android.util.AttributeSet
import android.view.TextureView
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi

/**
 * A video surface that fills its bounds and crops, with no library behind it.
 *
 * PlayerView would do this in one line, and it costs about 780 KB of APK for the whole
 * media3-ui surface: control layouts, its own resources and a second half-megabyte of dex.
 * The app draws every control itself and needs exactly one thing from that library, a
 * cropped video rectangle, so this is that one thing.
 *
 * TextureView rather than SurfaceView on purpose: a SurfaceView lives in its own window
 * layer, so the scrim and the text drawn over it would end up behind it.
 */
class CroppedVideoView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : TextureView(context, attrs) {

    private var videoWidth = 0
    private var videoHeight = 0
    private var pixelRatio = 1f

    /** Called by the player's own video-size callback, so the crop follows the clip. */
    fun setVideoAspect(width: Int, height: Int, ratio: Float) {
        videoWidth = width
        videoHeight = height
        pixelRatio = if (ratio > 0f) ratio else 1f
        applyCrop()
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        applyCrop()
    }

    /**
     * Centre-crop: scale the picture on the axis that has room to spare and let the other
     * axis run past the edge, which the view clips. The result is the same "cover" fit the
     * artwork uses, so a clip never shows a letterbox bar.
     */
    private fun applyCrop() {
        if (videoWidth <= 0 || videoHeight <= 0 || width == 0 || height == 0) return
        val videoAspect = (videoWidth * pixelRatio) / videoHeight
        val viewAspect = width.toFloat() / height
        val ratio = videoAspect / viewAspect
        val matrix = Matrix()
        if (ratio > 1f) {
            // Wider than the view: fill the width, crop top and bottom.
            matrix.setScale(ratio, 1f, width / 2f, height / 2f)
        } else if (ratio < 1f) {
            // Taller than the view: fill the height, crop the sides.
            matrix.setScale(1f, 1f / ratio, width / 2f, height / 2f)
        }
        setTransform(matrix)
    }
}

/**
 * The player's picture, cropped to fill [modifier]'s bounds. Callers own the player; this
 * only attaches a surface to it and takes it away again.
 */
@OptIn(UnstableApi::class)
@Composable
fun CroppedVideo(
    player: Player,
    modifier: Modifier = Modifier,
    onRenderedFirstFrame: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val view = remember { CroppedVideoView(context) }

    DisposableEffect(player, view) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                view.setVideoAspect(videoSize.width, videoSize.height, videoSize.pixelWidthHeightRatio)
            }

            override fun onRenderedFirstFrame() {
                onRenderedFirstFrame?.invoke()
            }
        }
        player.addListener(listener)
        player.setVideoTextureView(view)
        val current = player.videoSize
        if (current.width > 0) {
            view.setVideoAspect(current.width, current.height, current.pixelWidthHeightRatio)
        }
        onDispose {
            player.removeListener(listener)
            player.clearVideoTextureView(view)
        }
    }

    AndroidView(factory = { view }, modifier = modifier)
}
