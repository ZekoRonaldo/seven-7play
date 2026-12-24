package com.seven.play7.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seven.play7.ui.components.MiniPlayer
import com.seven.play7.ui.viewmodel.LibraryViewModel
import com.seven.play7.ui.viewmodel.PlayerViewModel

/** Resolves the current track for the mini player and wires it to the shared player. */
@Composable
fun MiniPlayerHost(onOpen: () -> Unit) {
    val playerVm: PlayerViewModel = hiltViewModel()
    val libraryVm: LibraryViewModel = hiltViewModel()
    val player by playerVm.state.collectAsStateWithLifecycle()
    val library by libraryVm.state.collectAsStateWithLifecycle()
    val track = library.tracks.firstOrNull { it.id == player.trackId }
    if (player.trackId > 0) {
        MiniPlayer(
            title = track?.title ?: player.title,
            artist = track?.displayArtist ?: player.artist,
            artwork = track?.artworkUri,
            isPlaying = player.isPlaying,
            progress = if (player.durationMs > 0) player.positionMs.toFloat() / player.durationMs else 0f,
            onToggle = { playerVm.toggle() },
            onClick = onOpen,
        )
    }
}
