package com.seven.play7.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.ui.components.IconCircle
import com.seven.play7.ui.components.NavTab
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.viewmodel.LibraryViewModel
import com.seven.play7.ui.viewmodel.PlayerViewModel
import com.seven.play7.R

@Composable
fun SearchScreen(nav: NavHostController, onOpenPlayer: () -> Unit) {
    val vm: LibraryViewModel = hiltViewModel()
    val playerVm: PlayerViewModel = hiltViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val playlistVm: com.seven.play7.ui.viewmodel.PlaylistViewModel = hiltViewModel()
    val playlists by playlistVm.playlists.collectAsStateWithLifecycle()
    val favorites by vm.favoriteIds.collectAsStateWithLifecycle()
    var addToPlaylist by remember { mutableStateOf<com.seven.play7.data.Track?>(null) }

    AuroraScaffold(
        nav = nav,
        selectedTab = NavTab.SEARCH,
        miniPlayer = { MiniPlayerHost(onOpen = onOpenPlayer) },
    ) {
        SearchContent(
            query = state.query,
            tracks = state.tracks,
            onQueryChange = vm::setQuery,
            onClear = { vm.setQuery("") },
            onPlay = { index ->
                vm.recordPlayed(state.tracks[index].id)
                playerVm.playQueue(state.tracks, index)
                onOpenPlayer()
            },
            onMenu = { nav.navigate(com.seven.play7.nav.Routes.audioInfo(it.id)) },
            onAddToPlaylist = { addToPlaylist = it },
            favoriteIds = favorites,
            onToggleFavorite = { vm.toggleFavorite(it.id) },
        )
    }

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
fun SearchContent(
    query: String,
    tracks: List<com.seven.play7.data.Track>,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onPlay: (Int) -> Unit,
    onMenu: (com.seven.play7.data.Track) -> Unit,
    onAddToPlaylist: ((com.seven.play7.data.Track) -> Unit)? = null,
    favoriteIds: List<Long> = emptyList(),
    onToggleFavorite: ((com.seven.play7.data.Track) -> Unit)? = null,
) {
    val c = AuroraTheme.colors
    // AuroraBackground's content is a Box. Without this Column the title, the
    // field and the results were all children of it and drew over each other.
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.search), color = c.textPrimary, style = MaterialTheme.typography.headlineMedium)
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(52.dp)
                .clip(RoundedCornerShape(18.dp)).background(c.cardFill).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Search, null, tint = c.textSecondary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(10.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(stringResource(R.string.songs_artists_albums), color = c.textTertiary, style = MaterialTheme.typography.bodyLarge)
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.textPrimary),
                    cursorBrush = SolidColor(c.accent),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Search),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                IconCircle(Icons.Rounded.Close, size = 30.dp, onClick = onClear)
            }
        }
        Spacer(Modifier.height(10.dp))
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
