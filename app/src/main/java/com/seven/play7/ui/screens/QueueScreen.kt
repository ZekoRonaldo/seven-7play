package com.seven.play7.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.nav.openPlayer
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.components.IconCircle
import com.seven.play7.ui.components.MiniPlayer
import com.seven.play7.ui.components.PillButton
import com.seven.play7.ui.components.SongRow
import com.seven.play7.ui.theme.AuroraTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import com.seven.play7.ui.viewmodel.LibraryViewModel
import com.seven.play7.ui.viewmodel.PlaylistViewModel
import com.seven.play7.ui.viewmodel.PlayerViewModel
import com.seven.play7.R

@Composable
fun QueueScreen(nav: NavHostController) {
    val playerVm: PlayerViewModel = hiltViewModel()
    val libraryVm: LibraryViewModel = hiltViewModel()
    val playlistVm: PlaylistViewModel = hiltViewModel()
    val player by playerVm.state.collectAsStateWithLifecycle()
    val library by libraryVm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val savedMessage = stringResource(R.string.saved_to_playlists)
    val queue = player.queueIds.mapNotNull { id -> library.tracks.firstOrNull { it.id == id } }
    val current = library.tracks.firstOrNull { it.id == player.trackId }

    QueueContent(
        queue = queue,
        current = current,
        player = player,
        onBack = { nav.popBackStack() },
        onMore = { nav.navigate(com.seven.play7.nav.Routes.PLAYLISTS) },
        onClear = { playerVm.clearQueue() },
        onPlayIndex = { playerVm.seekToIndex(it) },
        onRemove = { playerVm.removeFromQueue(it) },
        onMove = { from, to -> playerVm.moveInQueue(from, to) },
        onOpenPlayer = { nav.openPlayer() },
        onToggle = { playerVm.toggle() },
        onSave = { name ->
            playlistVm.create(name) { id -> queue.forEach { playlistVm.addTrack(id, it.id) } }
            Toast.makeText(context, savedMessage, Toast.LENGTH_SHORT).show()
        },
    )
}

/** Stateless Queue body. */
@Composable
fun QueueContent(
    queue: List<com.seven.play7.data.Track>,
    current: com.seven.play7.data.Track?,
    player: com.seven.play7.playback.PlayerUiState,
    onBack: () -> Unit,
    onMore: () -> Unit,
    onClear: () -> Unit,
    onPlayIndex: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onMove: (Int, Int) -> Unit,
    onOpenPlayer: () -> Unit,
    onToggle: () -> Unit,
    onSave: (String) -> Unit,
) {
    val fallbackName = stringResource(R.string.saved_queue)
    val c = AuroraTheme.colors
    var showSave by remember { mutableStateOf(false) }
    var saveName by remember { mutableStateOf("") }
    var draggingIndex by remember { mutableIntStateOf(-1) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val rowHeightPx = with(density) { 70.dp.toPx() }

    if (showSave) {
        AlertDialog(
            onDismissRequest = { showSave = false },
            title = { Text(stringResource(R.string.save_queue_as_playlist)) },
            text = {
                androidx.compose.foundation.text.BasicTextField(
                    value = saveName,
                    onValueChange = { saveName = it },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.textPrimary),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSave(saveName.trim().ifBlank { fallbackName })
                    showSave = false
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { showSave = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(
                title = stringResource(R.string.queue_title, queue.size),
                onBack = onBack,
                trailing = { IconCircle(Icons.Rounded.MoreVert, onClick = onMore) },
            )
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PillButton(stringResource(R.string.clear), icon = Icons.Rounded.DeleteSweep, modifier = Modifier.weight(1f), onClick = onClear)
                PillButton(stringResource(R.string.save),
                    icon = Icons.Rounded.PlaylistAdd,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (queue.isEmpty()) {
                            showSave = false
                        } else {
                            saveName = "Queue ${java.text.SimpleDateFormat("d MMM HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}"
                            showSave = true
                        }
                    },
                )
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.weight(1f)) {
                if (queue.isEmpty()) {
                    EmptyState(stringResource(R.string.queue_is_empty), stringResource(R.string.add_songs_from_your_library_to_see_them_))
                } else {
                    LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                        itemsIndexed(queue, key = { index, track -> "${track.id}-$index" }) { index, track ->
                            Row(
                                Modifier.graphicsLayer {
                                    if (index == draggingIndex) translationY = dragOffset
                                },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "${index + 1}",
                                    color = c.textSecondary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                )
                                Box(Modifier.weight(1f)) {
                                    SongRow(
                                        title = track.title,
                                        artist = track.displayArtist,
                                        artwork = track.artworkUri,
                                        onClick = { onPlayIndex(index) },
                                    )
                                }
                                IconCircle(
                                    Icons.Rounded.Menu,
                                    size = 34.dp,
                                    modifier = Modifier.pointerInput(index, queue.size) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { draggingIndex = index; dragOffset = 0f },
                                            onDrag = { change, amount ->
                                                change.consume()
                                                dragOffset += amount.y
                                            },
                                            onDragEnd = {
                                                val rows = (dragOffset / rowHeightPx).roundToInt()
                                                if (rows != 0) {
                                                    val target = (index + rows).coerceIn(0, queue.lastIndex)
                                                    if (target != index) onMove(index, target)
                                                }
                                                draggingIndex = -1
                                                dragOffset = 0f
                                            },
                                            onDragCancel = { draggingIndex = -1; dragOffset = 0f },
                                        )
                                    },
                                )
                                IconCircle(Icons.Rounded.MoreVert, size = 34.dp, onClick = { onRemove(index) })
                            }
                        }
                    }
                }
            }
            if (current != null) {
                MiniPlayer(
                    title = current.title,
                    artist = current.displayArtist,
                    artwork = current.artworkUri,
                    isPlaying = player.isPlaying,
                    progress = if (player.durationMs > 0) player.positionMs.toFloat() / player.durationMs else 0f,
                    onToggle = onToggle,
                    onClick = onOpenPlayer,
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
