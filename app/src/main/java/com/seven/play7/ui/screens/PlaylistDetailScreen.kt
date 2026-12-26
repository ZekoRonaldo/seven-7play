package com.seven.play7.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.R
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
    val favorites by libraryVm.favoriteIds.collectAsStateWithLifecycle()
    val entriesFlow = remember(playlistId) { playlistVm.entries(playlistId) }
    val entries by entriesFlow.collectAsStateWithLifecycle()
    val playlist = playlists.firstOrNull { it.id == playlistId }
    // One row per playlist entry, so the same song twice is two rows, keyed by its position.
    val byId = library.tracks.associateBy { it.id }
    val rows = entries.mapNotNull { entry -> byId[entry.trackId]?.let { entry to it } }
    val tracks = rows.map { it.second }

    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(title = playlist?.name ?: stringResource(R.string.playlist), onBack = { nav.popBackStack() })
            TrackList(
                tracks = tracks,
                onPlay = { index ->
                    playerVm.playQueue(tracks, index)
                    nav.openPlayer()
                },
                onMenu = { track ->
                    rows.firstOrNull { it.second.id == track.id }?.let { (entry, _) ->
                        playlistVm.removeEntry(playlistId, entry.position)
                    }
                },
                keyFor = { index -> rows[index].first.position },
                isFavorite = { it.id in favorites },
                onToggleFavorite = { libraryVm.toggleFavorite(it.id) },
                onAddToPlaylist = { track ->
                    playlistVm.addTrack(playlistId, track.id)
                },
                // Drag to reorder. Built from the playlist's own rows, so an entry
                // whose file is missing from the library is not silently dropped.
                onMove = { from, to ->
                    val ordered = entries.map { it.trackId }.toMutableList()
                    val fromEntry = entries.indexOfFirst { it.position == rows[from].first.position }
                    val toEntry = entries.indexOfFirst { it.position == rows[to].first.position }
                    if (fromEntry >= 0 && toEntry >= 0) {
                        val moved = ordered.removeAt(fromEntry)
                        ordered.add(toEntry, moved)
                        playlistVm.reorder(playlistId, ordered)
                    }
                },
            )
        }
    }
}
