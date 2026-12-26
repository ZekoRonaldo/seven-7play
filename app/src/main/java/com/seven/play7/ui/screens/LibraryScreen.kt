package com.seven.play7.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.data.SortOrder
import com.seven.play7.data.formatDuration
import com.seven.play7.nav.Routes
import com.seven.play7.ui.components.GlassCard
import com.seven.play7.ui.components.IconCircle
import com.seven.play7.ui.components.NavTab
import com.seven.play7.ui.components.PillButton
import com.seven.play7.ui.components.SongRow
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.viewmodel.LibraryUiState
import com.seven.play7.ui.viewmodel.LibraryViewModel
import com.seven.play7.ui.viewmodel.PlayerViewModel
import com.seven.play7.R

enum class LibraryTab(@androidx.annotation.StringRes val labelRes: Int) {
    SONGS(R.string.songs),
    ALBUMS(R.string.albums),
    ARTISTS(R.string.artists),
    GENRES(R.string.genres),
    FOLDERS(R.string.folders),
}

@Composable
fun LibraryScreen(
    nav: NavHostController,
    onOpenPlayer: () -> Unit,
    // Home's Genres tile opens this screen already on its Genres tab.
    initialTab: LibraryTab? = null,
) {
    val vm: LibraryViewModel = hiltViewModel()
    val playerVm: PlayerViewModel = hiltViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val favoriteIds by vm.favoriteIds.collectAsStateWithLifecycle()
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        vm.refresh()
        onPauseOrDispose { }
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val playlistVm: com.seven.play7.ui.viewmodel.PlaylistViewModel = hiltViewModel()
    val playlists by playlistVm.playlists.collectAsStateWithLifecycle()
    var addToPlaylist by remember { mutableStateOf<com.seven.play7.data.Track?>(null) }
    var addSelectionToPlaylist by remember { mutableStateOf<List<Long>?>(null) }

    AuroraScaffold(
        nav = nav,
        selectedTab = NavTab.LIBRARY,
        miniPlayer = { MiniPlayerHost(onOpen = onOpenPlayer) },
    ) {
        LibraryContent(
            state = state,
            favoriteIds = favoriteIds,
            initialTab = initialTab,
            onSort = { vm.setSortOrder(it) },
            onPlay = { index ->
                vm.recordPlayed(state.tracks[index].id)
                playerVm.playQueue(state.tracks, index)
                onOpenPlayer()
            },
            onMenu = { nav.navigate(Routes.audioInfo(it.id)) },
            onPlayNext = { playerVm.playNext(it) },
            onAddToQueue = { playerVm.addToQueue(it) },
            onToggleFavorite = { vm.toggleFavorite(it.id) },
            onAddToPlaylist = { addToPlaylist = it },
            onAddSelectedToPlaylist = { ids -> addSelectionToPlaylist = ids },
            onAddSelectedToQueue = { ids ->
                // In the order he sees them, so the queue matches the list.
                ids.forEach { id -> state.tracks.firstOrNull { it.id == id }?.let(playerVm::addToQueue) }
            },
            onPlaySelectedNext = { ids ->
                // playNext inserts directly after the current song, so insert backwards to
                // leave the selection in list order.
                ids.mapNotNull { id -> state.tracks.firstOrNull { it.id == id } }
                    .asReversed()
                    .forEach(playerVm::playNext)
            },
            onRemoveSelected = { ids -> vm.removeFromLibrary(ids.toSet()) },
            onOpenSettings = {
                runCatching {
                    context.startActivity(
                        android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            .setData(android.net.Uri.parse("package:${context.packageName}"))
                            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            },
            onScan = { vm.refresh() },
            onPlaylists = { nav.navigate(Routes.PLAYLISTS) },
            onAlbum = { id -> nav.navigate(Routes.album(id)) },
            onArtist = { name -> nav.navigate(Routes.artist(name)) },
            onGenre = { name -> nav.navigate(Routes.genre(name)) },
            onFolder = { path -> nav.navigate(Routes.folder(path)) },
        )
    }

    addSelectionToPlaylist?.let { ids ->
        com.seven.play7.ui.components.AddToPlaylistDialog(
            tracks = state.tracks.filter { it.id in ids },
            playlists = playlists,
            onPick = { playlistId ->
                playlistVm.addTracks(playlistId, ids)
                addSelectionToPlaylist = null
            },
            onCreate = { name ->
                playlistVm.create(name) { id ->
                    playlistVm.addTracks(id, ids)
                    addSelectionToPlaylist = null
                }
            },
            onDismiss = { addSelectionToPlaylist = null },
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

/** Stateless Library body: tabs, sort row and the grouped lists. */
@Composable
fun LibraryContent(
    state: LibraryUiState,
    favoriteIds: List<Long>,
    initialTab: LibraryTab? = null,
    onSort: (SortOrder) -> Unit,
    onPlay: (Int) -> Unit,
    onMenu: (com.seven.play7.data.Track) -> Unit,
    onPlayNext: (com.seven.play7.data.Track) -> Unit,
    onAddToQueue: (com.seven.play7.data.Track) -> Unit,
    onToggleFavorite: (com.seven.play7.data.Track) -> Unit,
    onPlaylists: () -> Unit,
    onAlbum: (Long) -> Unit,
    onArtist: (String) -> Unit,
    onGenre: (String) -> Unit,
    onFolder: (String) -> Unit,
    onAddToPlaylist: ((com.seven.play7.data.Track) -> Unit)? = null,
    // The selection bar's four actions, given the chosen songs in list order.
    onAddSelectedToPlaylist: ((List<Long>) -> Unit)? = null,
    onAddSelectedToQueue: ((List<Long>) -> Unit)? = null,
    onPlaySelectedNext: ((List<Long>) -> Unit)? = null,
    onRemoveSelected: ((List<Long>) -> Unit)? = null,
    onOpenSettings: () -> Unit = {},
    onScan: () -> Unit = {},
    // Frames can open the screen with songs already chosen; the app always starts empty.
    initialSelection: Set<Long> = emptySet(),
    // A song can appear twice (a playlist, a queue), so a row's identity is its
    // position by default, never the track id.
    keyFor: (Int) -> Any = { it },
    // Given, the list grows a drag handle and reports moves: the playlist's
    // "drag to reorder" from the spec.
    onMove: ((from: Int, to: Int) -> Unit)? = null,
) {
    var draggingIndex by remember { mutableIntStateOf(-1) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val rowHeightPx = with(androidx.compose.ui.platform.LocalDensity.current) { 72.dp.toPx() }
    val c = AuroraTheme.colors
    var tab by remember { mutableStateOf(initialTab ?: LibraryTab.SONGS) }
    var showSort by remember { mutableStateOf(false) }
    // Which songs are chosen. Empty means no selection, so a tap plays.
    var selectedIds by remember { mutableStateOf(initialSelection) }
    val selectionActive = selectedIds.isNotEmpty()
    val chosen = state.tracks.map { it.id }.filter { it in selectedIds }

    Column(Modifier.fillMaxSize()) {
        if (selectionActive) {
            // The bar replaces the title while songs are chosen, so the count and what can be
            // done with them are the only things on screen. Icons carry content descriptions.
            Row(
                Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconCircle(
                    Icons.Rounded.Close,
                    size = 36.dp,
                    onClick = { selectedIds = emptySet() },
                    contentDescription = stringResource(R.string.clear_selection),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(R.string.selected_count, selectedIds.size),
                    color = c.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconCircle(
                    Icons.Rounded.PlaylistAdd,
                    size = 34.dp,
                    onClick = { onAddSelectedToPlaylist?.invoke(chosen) },
                    contentDescription = stringResource(R.string.add_to_playlist),
                )
                Spacer(Modifier.width(4.dp))
                IconCircle(
                    Icons.AutoMirrored.Rounded.QueueMusic,
                    size = 34.dp,
                    onClick = { onAddSelectedToQueue?.invoke(chosen) },
                    contentDescription = stringResource(R.string.add_to_queue),
                )
                Spacer(Modifier.width(4.dp))
                IconCircle(
                    Icons.Rounded.PlaylistPlay,
                    size = 34.dp,
                    onClick = { onPlaySelectedNext?.invoke(chosen) },
                    contentDescription = stringResource(R.string.play_next),
                )
                Spacer(Modifier.width(4.dp))
                IconCircle(
                    Icons.Rounded.VisibilityOff,
                    size = 34.dp,
                    onClick = {
                        onRemoveSelected?.invoke(chosen)
                        selectedIds = emptySet()
                    },
                    contentDescription = stringResource(R.string.remove_from_library),
                )
            }
        } else {
            Row(
                Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.library), color = c.textPrimary, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                IconCircle(Icons.Rounded.Sort, onClick = { showSort = !showSort })
                IconCircle(Icons.Rounded.MoreVert, onClick = onPlaylists)
            }
        }
        // Playlists also has its Home tile again; this row stays as the one-tap route to it
        // from inside the Library, where the tabs sit.
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                .background(c.cardFill)
                .clickable(onClick = onPlaylists)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            com.seven.play7.ui.theme.SevenIconTile(icon = com.seven.play7.ui.theme.SevenIcons.Playlists, size = 30.dp)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.playlists), color = c.textPrimary, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            com.seven.play7.ui.screens.ForwardChevron(tint = c.textTertiary, size = 20.dp)
        }
        if (showSort) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SortOrder.entries.forEach { order ->
                    PillButton(
                        text = stringResource(order.labelRes),
                        selected = order == state.sortOrder,
                        height = 34.dp,
                        onClick = { onSort(order); showSort = false },
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LibraryTab.entries.forEach { entry ->
                PillButton(text = stringResource(entry.labelRes), selected = entry == tab, height = 36.dp, onClick = { tab = entry })
            }
        }
        Spacer(Modifier.height(8.dp))
        if (state.permissionDenied && state.tracks.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.no_access_to_your_music),
                subtitle = stringResource(R.string.android_is_blocking_audio_access_allow_i_2),
                action = stringResource(R.string.open_settings),
                onAction = onOpenSettings,
                icon = com.seven.play7.ui.theme.SevenIcons.Permissions,
            )
            return@Column
        }
        // Nothing in the library at all is not the same as nothing matching a filter:
        // it needs a way forward, the same Scan the Home screen offers.
        if (state.tracks.isEmpty() && !state.scanning) {
            EmptyState(
                title = stringResource(R.string.no_music_yet),
                subtitle = stringResource(R.string.grant_access_to_your_audio_files_and_sev),
                action = stringResource(R.string.scan_now),
                onAction = onScan,
                icon = com.seven.play7.ui.theme.SevenIcons.Library,
            )
            return@Column
        }
        when (tab) {
            LibraryTab.SONGS -> TrackList(
                tracks = state.tracks,
                onPlay = onPlay,
                selectionActive = selectionActive,
                selectedIds = selectedIds,
                onToggleSelect = { track ->
                    selectedIds = if (track.id in selectedIds) selectedIds - track.id else selectedIds + track.id
                },
                onLongSelect = { track -> selectedIds = selectedIds + track.id },
                trailingFor = { formatDuration(it.durationMs) },
                onMenu = onMenu,
                onPlayNext = onPlayNext,
                onAddToQueue = onAddToQueue,
                isFavorite = { it.id in favoriteIds },
                onToggleFavorite = onToggleFavorite,
                onAddToPlaylist = onAddToPlaylist,
            )
            LibraryTab.ALBUMS -> GroupList(state.albums.map { it.name to "${it.artist} - ${it.trackCount} songs" }) { index ->
                onAlbum(state.albums[index].id)
            }
            LibraryTab.ARTISTS -> GroupList(state.artists.map { it.name to "${it.trackCount} songs - ${it.albumCount} albums" }) { index ->
                onArtist(state.artists[index].name)
            }
            LibraryTab.GENRES -> GroupList(state.genres.map { it.name to "${it.trackCount} songs" }) { index ->
                onGenre(state.genres[index].name)
            }
            LibraryTab.FOLDERS -> GroupList(state.folders.map { it.name to "${it.trackCount} songs" }) { index ->
                onFolder(state.folders[index].path)
            }
        }
    }
}

@Composable
private fun GroupList(items: List<Pair<String, String>>, onOpen: (Int) -> Unit) {
    val c = AuroraTheme.colors
    if (items.isEmpty()) {
        EmptyState(stringResource(R.string.nothing_here_yet), stringResource(R.string.scan_your_library_to_fill_this_tab))
        return
    }
    LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp)) {
        items(items.indices.toList()) { index ->
            val (title, subtitle) = items[index]
            GlassCard(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                radius = 18.dp,
                onClick = { onOpen(index) },
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(title, color = c.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                        Text(subtitle, color = c.textSecondary, style = MaterialTheme.typography.bodyMedium)
                    }
                    Icon(Icons.Rounded.PlaylistPlay, null, tint = c.accent)
                }
            }
        }
    }
}

@Composable
fun TrackList(
    tracks: List<com.seven.play7.data.Track>,
    onPlay: (Int) -> Unit,
    onLongPress: (com.seven.play7.data.Track) -> Unit = {},
    // Multi-select: a long press starts it, a tap then adds or removes, and a tap with
    // nothing selected plays the song as it always did.
    selectionActive: Boolean = false,
    selectedIds: Set<Long> = emptySet(),
    onToggleSelect: ((com.seven.play7.data.Track) -> Unit)? = null,
    onLongSelect: ((com.seven.play7.data.Track) -> Unit)? = null,
    trailingFor: (com.seven.play7.data.Track) -> String? = { null },
    onMenu: ((com.seven.play7.data.Track) -> Unit)? = null,
    leadingFor: ((Int) -> String?)? = null,
    onPlayNext: ((com.seven.play7.data.Track) -> Unit)? = null,
    onAddToQueue: ((com.seven.play7.data.Track) -> Unit)? = null,
    isFavorite: (com.seven.play7.data.Track) -> Boolean = { false },
    onToggleFavorite: ((com.seven.play7.data.Track) -> Unit)? = null,
    onAddToPlaylist: ((com.seven.play7.data.Track) -> Unit)? = null,
    // A song can appear twice (a playlist, a queue), so a row's identity is its
    // position by default, never the track id.
    keyFor: (Int) -> Any = { it },
    // Given, the list grows a drag handle and reports moves: the playlist's
    // "drag to reorder" from the spec.
    onMove: ((from: Int, to: Int) -> Unit)? = null,
) {
    var draggingIndex by remember { mutableIntStateOf(-1) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val rowHeightPx = with(androidx.compose.ui.platform.LocalDensity.current) { 72.dp.toPx() }
    if (tracks.isEmpty()) {
        EmptyState(stringResource(R.string.no_tracks), stringResource(R.string.nothing_matches_here_yet))
        return
    }
    LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp)) {
        items(tracks.indices.toList(), key = keyFor) { index ->
            val track = tracks[index]
            Row(
                Modifier.graphicsLayer {
                    if (index == draggingIndex) translationY = dragOffset
                },
                verticalAlignment = Alignment.CenterVertically,
            ) {
            Box(Modifier.weight(1f)) {
            SongRow(
                title = track.title,
                artist = track.displayArtist,
                artwork = track.artworkUri,
                trailingText = trailingFor(track),
                selected = track.id in selectedIds,
                onLongClick = onLongSelect?.let { fn -> { fn(track) } },
                onClick = {
                    if (selectionActive && onToggleSelect != null) onToggleSelect(track) else onPlay(index)
                },
                leading = leadingFor?.let { fn ->
                    { Text(fn(index) ?: "", color = AuroraTheme.colors.textSecondary, style = MaterialTheme.typography.bodyMedium) }
                },
                trailing = {
                    com.seven.play7.ui.components.TrackMenu(
                        track = track,
                        isFavorite = isFavorite(track),
                        onToggleFavorite = { onToggleFavorite?.invoke(track) },
                        onPlayNext = { onPlayNext?.invoke(track) },
                        onAddToQueue = { onAddToQueue?.invoke(track) },
                        onInfo = { onMenu?.invoke(track) },
                        onAddToPlaylist = onAddToPlaylist?.let { fn -> { fn(track) } },
                    ) { open ->
                        IconCircle(
                            Icons.Rounded.MoreVert,
                            size = 32.dp,
                            onClick = open,
                            contentDescription = stringResource(R.string.more_options),
                        )
                    }
                },
            )
            }
            if (onMove != null) {
                IconCircle(
                    Icons.Rounded.Menu,
                    size = 34.dp,
                    contentDescription = stringResource(R.string.drag_to_reorder),
                    modifier = Modifier.pointerInput(index, tracks.size) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { draggingIndex = index; dragOffset = 0f },
                            onDrag = { change, amount ->
                                change.consume()
                                dragOffset += amount.y
                            },
                            onDragEnd = {
                                val rows = (dragOffset / rowHeightPx).roundToInt()
                                if (rows != 0) {
                                    val target = (index + rows).coerceIn(0, tracks.lastIndex)
                                    if (target != index) onMove.invoke(index, target)
                                }
                                draggingIndex = -1
                                dragOffset = 0f
                            },
                            onDragCancel = { draggingIndex = -1; dragOffset = 0f },
                        )
                    },
                )
            }
            }
        }
    }
}
