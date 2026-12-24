package com.seven.play7.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.nav.openPlayer
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.viewmodel.LibraryViewModel
import com.seven.play7.ui.viewmodel.PlayerViewModel
import com.seven.play7.ui.viewmodel.PlaylistViewModel

@Composable
fun PlaylistDetailScreen(nav: NavHostController, playlistId: Long) {
    val playlistVm: PlaylistViewModel = hiltViewModel()
    val libraryVm: LibraryViewModel = hiltViewModel()
    val playerVm: PlayerViewModel = hiltViewModel()
    val library by libraryVm.state.collectAsStateWithLifecycle()
    val playlists by playlistVm.playlists.collectAsStateWithLifecycle()
    val trackIds by playlistVm.trackIds(playlistId).collectAsStateWithLifecycle()
    val playlist = playlists.firstOrNull { it.id == playlistId }
    val tracks = trackIds.mapNotNull { id -> library.tracks.firstOrNull { it.id == id } }

    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(title = playlist?.name ?: "Playlist", onBack = { nav.popBackStack() })
            TrackList(
                tracks = tracks,
                onPlay = { index ->
                    playerVm.playQueue(tracks, index)
                    nav.openPlayer()
                },
                onMenu = { track -> playlistVm.removeTrack(playlistId, track.id) },
            )
        }
    }
}
