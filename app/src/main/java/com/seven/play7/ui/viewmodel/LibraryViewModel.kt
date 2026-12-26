package com.seven.play7.ui.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seven.play7.data.Album
import com.seven.play7.data.Artist
import com.seven.play7.data.Folder
import com.seven.play7.data.Genre
import com.seven.play7.data.MediaLibraryRepository
import com.seven.play7.data.SettingsRepository
import com.seven.play7.data.SortOrder
import com.seven.play7.data.scanFolderPath
import com.seven.play7.data.Track
import com.seven.play7.data.db.FavoriteDao
import com.seven.play7.data.db.FavoriteEntity
import com.seven.play7.data.db.HistoryDao
import com.seven.play7.data.db.HistoryEntity
import com.seven.play7.data.search
import com.seven.play7.data.sortedBy
import com.seven.play7.data.toAlbums
import com.seven.play7.data.toArtists
import com.seven.play7.data.toFolders
import com.seven.play7.data.toGenres
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LibraryUiState(
    val tracks: List<Track> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val folders: List<Folder> = emptyList(),
    val scanning: Boolean = false,
    val permissionDenied: Boolean = false,
    val query: String = "",
    val sortOrder: SortOrder = SortOrder.TITLE_ASC,
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val library: MediaLibraryRepository,
    private val settings: SettingsRepository,
    private val favorites: FavoriteDao,
    private val history: HistoryDao,
    private val errors: com.seven.play7.playback.PlaybackErrors,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val sortOverride = MutableStateFlow<SortOrder?>(null)

    val favoriteIds: StateFlow<List<Long>> = favorites.observeIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val recentIds: StateFlow<List<Long>> = history.observeAll()
        .map { list -> list.map { it.trackId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val mostPlayedIds: StateFlow<List<Long>> = history.observeMostPlayed()
        .map { list -> list.map { it.trackId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val playCounts: StateFlow<Map<Long, Int>> = history.observeMostPlayed()
        .map { list -> list.associate { it.trackId to it.playCount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val state: StateFlow<LibraryUiState> = combine(
        library.tracks,
        library.scanning,
        library.permissionDenied,
        query,
        settings.settings,
        sortOverride,
        playCounts,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allTracks = values[0] as List<Track>
        val scanning = values[1] as Boolean
        val denied = values[2] as Boolean
        val q = values[3] as String
        val prefs = values[4] as com.seven.play7.data.AppSettings
        val override = values[5] as SortOrder?
        val counts = values[6] as Map<Long, Int>
        val order = override ?: prefs.sortOrder
        // Removed songs stay in the scan but not in the library. The file is untouched, so a
        // rescan finds it again and it comes back the moment he restores it.
        val tracks = allTracks.filter { it.id !in prefs.hiddenTracks }
        val filtered = tracks.search(q).sortedBy(order, counts)
        LibraryUiState(
            tracks = filtered,
            albums = filtered.toAlbums(),
            artists = filtered.toArtists(),
            genres = filtered.toGenres(),
            folders = filtered.toFolders(),
            scanning = scanning,
            permissionDenied = denied,
            query = q,
            sortOrder = order,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun hasAudioPermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    }

    private var toldAboutPermission = false

    fun refresh() {
        viewModelScope.launch {
            if (!hasAudioPermission()) {
                library.markPermissionDenied()
                // Once, not on every refresh: the screens already explain the state.
                if (!toldAboutPermission) {
                    toldAboutPermission = true
                    errors.post(context.getString(com.seven.play7.R.string.error_music_access_off))
                }
                return@launch
            }
            toldAboutPermission = false
            val prefs = settings.settings.first()
            val outcome = runCatching {
                library.scan(
                    ignoreShortClips = prefs.ignoreShortClips,
                    ignoredFolders = prefs.ignoredFolders,
                    includedFolders = prefs.scanFolders
                        .mapNotNull { runCatching { scanFolderPath(android.net.Uri.parse(it)) }.getOrNull() }
                        .toSet(),
                )
            }
            // A scan that fails says why in words, not with an exception.
            if (outcome.isFailure) {
                errors.post(context.getString(com.seven.play7.R.string.error_scan_failed))
            }
        }
    }

    /** Every folder on the device, so an excluded one can be turned back on. */
    val allFolders: StateFlow<List<com.seven.play7.data.Folder>> = library.allFolders

    /** Takes songs out of the library index. Nothing on disk is deleted or moved. */
    fun removeFromLibrary(ids: Set<Long>) = viewModelScope.launch {
        if (ids.isEmpty()) return@launch
        val current = settings.settings.first().hiddenTracks
        settings.setHiddenTracks(current + ids)
        // Said out loud, because the file is untouched and Settings can put it back.
        errors.post(context.getString(com.seven.play7.R.string.removed_from_library, ids.size))
    }

    fun restoreRemovedSongs() = viewModelScope.launch { settings.setHiddenTracks(emptySet()) }

    fun setIgnoreShortClips(value: Boolean) = viewModelScope.launch {
        settings.setIgnoreShortClips(value)
        refresh()
    }

    fun setFolderExcluded(path: String, excluded: Boolean) = viewModelScope.launch {
        val current = settings.settings.first().ignoredFolders
        settings.setIgnoredFolders(if (excluded) current + path else current - path)
        refresh()
    }

    fun setQuery(value: String) {
        query.value = value
    }

    fun setSortOrder(order: SortOrder) {
        sortOverride.value = order
        viewModelScope.launch { settings.setSortOrder(order) }
    }

    fun toggleFavorite(trackId: Long) {
        viewModelScope.launch {
            if (favorites.isFavorite(trackId)) favorites.remove(trackId)
            else favorites.add(FavoriteEntity(trackId))
        }
    }

    fun recordPlayed(trackId: Long) {
        viewModelScope.launch {
            val existing = history.byTrack(trackId)
            history.upsert(
                HistoryEntity(
                    trackId = trackId,
                    lastPlayedAt = System.currentTimeMillis(),
                    playCount = (existing?.playCount ?: 0) + 1,
                )
            )
        }
    }

    fun trackById(id: Long): Track? = state.value.tracks.firstOrNull { it.id == id }
}
