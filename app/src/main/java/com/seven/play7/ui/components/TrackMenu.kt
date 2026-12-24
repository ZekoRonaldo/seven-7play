package com.seven.play7.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.seven.play7.data.Track
import com.seven.play7.data.formatDuration
import com.seven.play7.R

/** The per-track overflow menu: real actions only. */
@Composable
fun TrackMenu(
    track: Track,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onInfo: () -> Unit,
    onAddToPlaylist: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    trigger: @Composable (open: () -> Unit) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Box(modifier) {
        trigger { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(if (isFavorite) R.string.remove_from_favorites else R.string.add_to_favorites)) },
                leadingIcon = { Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null) },
                onClick = { onToggleFavorite(); open = false },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.play_next)) },
                leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, null) },
                onClick = { onPlayNext(); open = false },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.add_to_queue)) },
                leadingIcon = { Icon(Icons.Rounded.Add, null) },
                onClick = { onAddToQueue(); open = false },
            )
            if (onAddToPlaylist != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.add_to_playlist)) },
                    leadingIcon = { Icon(Icons.Rounded.QueueMusic, null) },
                    onClick = { onAddToPlaylist(); open = false },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.share)) },
                leadingIcon = { Icon(Icons.Rounded.Share, null) },
                onClick = { shareTrack(context, track); open = false },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.audio_info)) },
                leadingIcon = { Icon(Icons.Rounded.Info, null) },
                onClick = { onInfo(); open = false },
            )
        }
    }
}

fun shareTrack(context: Context, track: Track) {
    val text = "${track.title} - ${track.displayArtist} (${formatDuration(track.durationMs)})"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        putExtra(Intent.EXTRA_SUBJECT, track.title)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_track)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}
