package com.seven.play7.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.nav.openPlayer
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.viewmodel.LibraryViewModel
import com.seven.play7.ui.viewmodel.PlayerViewModel

/** Generic list screen used for folders, albums, artists, genres and favourites. */
@Composable
fun TrackListScreen(
    nav: NavHostController,
    title: String,
    folderPath: String? = null,
    albumId: Long? = null,
    artistName: String? = null,
    genreName: String? = null,
    favoritesOnly: Boolean = false,
) {
    val libraryVm: LibraryViewModel = hiltViewModel()
    val playerVm: PlayerViewModel = hiltViewModel()
    val library by libraryVm.state.collectAsStateWithLifecycle()
    val favorites by libraryVm.favoriteIds.collectAsStateWithLifecycle()
    val playlistVm: com.seven.play7.ui.viewmodel.PlaylistViewModel = hiltViewModel()
    val playlists by playlistVm.playlists.collectAsStateWithLifecycle()
    var addToPlaylist by remember { mutableStateOf<com.seven.play7.data.Track?>(null) }

    val tracks = when {
        folderPath != null -> library.tracks.filter { it.folder == folderPath }
        albumId != null -> library.tracks.filter { it.albumId == albumId }
        artistName != null -> library.tracks.filter { it.displayArtist == artistName }
        genreName != null -> library.tracks.filter { (it.genre ?: "Unknown genre") == genreName }
        favoritesOnly -> library.tracks.filter { it.id in favorites }
        else -> library.tracks
    }.sortedWith(compareBy(nullsLast()) { it.trackNumber })

    TrackListContent(
        title = title,
        tracks = tracks,
        onBack = { nav.popBackStack() },
        onPlay = { index ->
            libraryVm.recordPlayed(tracks[index].id)
            playerVm.playQueue(tracks, index)
            nav.openPlayer()
        },
        onMenu = { nav.navigate(com.seven.play7.nav.Routes.audioInfo(it.id)) },
        onAddToPlaylist = { addToPlaylist = it },
        favoriteIds = favorites,
        onToggleFavorite = { libraryVm.toggleFavorite(it.id) },
    )

    addToPlaylist?.let { track ->
        com.seven.play7.ui.components.AddToPlaylistDialog(
            track = track,
            playlists = playlists,
            onPick = { playlistId -> playlistVm.addTrack(playlistId, track.id) },
            onCreate = { name -> playlistVm.create(name) { id -> playlistVm.addTrack(id, track.id) } },
            onDismiss = { addToPlaylist = null },
        )
    }
}

@Composable
fun TrackListContent(
    title: String,
    tracks: List<com.seven.play7.data.Track>,
    onBack: () -> Unit,
    onPlay: (Int) -> Unit,
    onMenu: (com.seven.play7.data.Track) -> Unit,
    onAddToPlaylist: ((com.seven.play7.data.Track) -> Unit)? = null,
    favoriteIds: List<Long> = emptyList(),
    onToggleFavorite: ((com.seven.play7.data.Track) -> Unit)? = null,
) {
    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(title = title, onBack = onBack)
            TrackList(
                tracks = tracks,
                onPlay = onPlay,
                onMenu = onMenu,
                onAddToPlaylist = onAddToPlaylist,
                isFavorite = { it.id in favoriteIds },
                onToggleFavorite = onToggleFavorite,
            )
        }
    }
}
