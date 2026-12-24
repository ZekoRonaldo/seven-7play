package com.seven.play7.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seven.play7.data.db.PlaylistDao
import com.seven.play7.data.db.PlaylistEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val dao: PlaylistDao,
) : ViewModel() {

    val playlists: StateFlow<List<PlaylistEntity>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun trackIds(playlistId: Long): StateFlow<List<Long>> = dao.observeTrackIds(playlistId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun create(name: String, onCreated: (Long) -> Unit = {}) = viewModelScope.launch {
        val id = dao.insert(PlaylistEntity(name = name))
        onCreated(id)
    }

    fun rename(id: Long, name: String) = viewModelScope.launch { dao.rename(id, name) }
    fun delete(id: Long) = viewModelScope.launch { dao.delete(id) }
    fun addTrack(playlistId: Long, trackId: Long) = viewModelScope.launch { dao.addTrack(playlistId, trackId) }
    fun removeTrack(playlistId: Long, trackId: Long) = viewModelScope.launch { dao.removeTrack(playlistId, trackId) }
    fun reorder(playlistId: Long, orderedIds: List<Long>) = viewModelScope.launch { dao.replaceOrder(playlistId, orderedIds) }
}
