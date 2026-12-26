package com.seven.play7.ui.components

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seven.play7.data.Track
import com.seven.play7.data.db.PlaylistWithCount
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.R

/**
 * Picks a playlist for a track, or makes a new one on the spot. Without this the
 * only way into a playlist was a queue you had already built.
 */
@Composable
fun AddToPlaylistDialog(
    track: Track,
    playlists: List<PlaylistWithCount>,
    onPick: (Long) -> Unit,
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit,
) = AddToPlaylistDialog(
    tracks = listOf(track),
    playlists = playlists,
    onPick = onPick,
    onCreate = onCreate,
    onDismiss = onDismiss,
)

/** The same sheet for a whole selection: the title says how many are going in. */
@Composable
fun AddToPlaylistDialog(
    tracks: List<Track>,
    playlists: List<PlaylistWithCount>,
    onPick: (Long) -> Unit,
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = AuroraTheme.colors
    val context = LocalContext.current
    var creating by remember { mutableStateOf(playlists.isEmpty()) }
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (creating) R.string.new_playlist else R.string.add_to_playlist)) },
        text = {
            if (creating) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.playlist_name)) },
                    placeholder = { Text(stringResource(R.string.chill_vibes)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        // One song is named; a selection is counted, because three titles
                        // in a row would not fit and would not tell him anything more.
                        if (tracks.size == 1) tracks.first().title
                        else stringResource(R.string.selected_count, tracks.size),
                        color = c.textSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    playlists.forEach { playlist ->
                        val addedMessage = stringResource(R.string.added_to_playlist, playlist.name)
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable {
                                    onPick(playlist.id)
                                    Toast.makeText(context, addedMessage, Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    playlist.name,
                                    color = c.textPrimary,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    androidx.compose.ui.res.pluralStringResource(
                                        com.seven.play7.R.plurals.song_count_plain,
                                        playlist.songCount,
                                        playlist.songCount,
                                    ),
                                    color = c.textSecondary,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.size(4.dp))
                    Box(Modifier.fillMaxWidth().clickable { creating = true }) {
                        Text(stringResource(R.string.new_playlist),
                            color = c.accent,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (creating) {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onCreate(name.trim())
                        onDismiss()
                    },
                ) { Text(stringResource(R.string.create_and_add)) }
            } else {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
            }
        },
        dismissButton = if (creating && playlists.isNotEmpty()) {
            { TextButton(onClick = { creating = false }) { Text(stringResource(R.string.back)) } }
        } else null,
    )
}
