package com.seven.play7.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seven.play7.data.db.FavoriteDao
import com.seven.play7.data.db.PlaylistDao
import com.seven.play7.data.db.PlaylistEntity
import com.seven.play7.data.db.PlaylistEntry
import com.seven.play7.data.db.PlaylistWithCount
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val dao: PlaylistDao,
    private val favorites: FavoriteDao,
) : ViewModel() {

    val playlists: StateFlow<List<PlaylistWithCount>> = dao.observeAllWithCounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favoriteCount: StateFlow<Int> = favorites.observeCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    // One flow per playlist, kept. A composable calls these on every recomposition,
    // and a fresh flow each time restarts at the empty initial value: the playlist
    // screen flashed empty and never settled. The map is the fix.
    private val trackIdFlows = mutableMapOf<Long, StateFlow<List<Long>>>()
    private val entryFlows = mutableMapOf<Long, StateFlow<List<PlaylistEntry>>>()

    fun trackIds(playlistId: Long): StateFlow<List<Long>> = synchronized(trackIdFlows) {
        trackIdFlows.getOrPut(playlistId) {
            dao.observeTrackIds(playlistId)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
        }
    }

    /** The playlist's rows with their positions, so a song in the list twice stays two rows. */
    fun entries(playlistId: Long): StateFlow<List<PlaylistEntry>> = synchronized(entryFlows) {
        entryFlows.getOrPut(playlistId) {
            dao.observeEntries(playlistId)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
        }
    }

    fun removeEntry(playlistId: Long, position: Int) = viewModelScope.launch {
        dao.deleteEntry(playlistId, position)
    }

    fun create(name: String, onCreated: (Long) -> Unit = {}) = viewModelScope.launch {
        val id = dao.insert(PlaylistEntity(name = name))
        onCreated(id)
    }

    fun rename(id: Long, name: String) = viewModelScope.launch { dao.rename(id, name) }
    fun delete(id: Long) = viewModelScope.launch { dao.deleteWithTracks(id) }
    fun addTrack(playlistId: Long, trackId: Long) = viewModelScope.launch { dao.addTrack(playlistId, trackId) }
    fun addTracks(playlistId: Long, trackIds: List<Long>) = viewModelScope.launch { dao.addTracks(playlistId, trackIds) }
    fun removeTrack(playlistId: Long, trackId: Long) = viewModelScope.launch { dao.removeTrack(playlistId, trackId) }
    fun reorder(playlistId: Long, orderedIds: List<Long>) = viewModelScope.launch { dao.replaceOrder(playlistId, orderedIds) }
}
