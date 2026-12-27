package com.seven.play7.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seven.play7.data.AppSettings
import com.seven.play7.data.SettingsRepository
import com.seven.play7.ui.theme.AuroraThemeName
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repo: SettingsRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = repo.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    fun setTheme(theme: AuroraThemeName) = viewModelScope.launch { repo.setTheme(theme) }
    fun setAccent(index: Int) = viewModelScope.launch { repo.setAccent(index) }
    fun setBlur(value: Boolean) = viewModelScope.launch { repo.setBlur(value) }
    fun setDynamicColor(value: Boolean) = viewModelScope.launch { repo.setDynamicColor(value) }
    fun setShowAlbumArt(value: Boolean) = viewModelScope.launch { repo.setShowAlbumArt(value) }
    fun setRoundedCorners(value: Boolean) = viewModelScope.launch { repo.setRoundedCorners(value) }
    fun setWaveStyle(value: Int) = viewModelScope.launch { repo.setWaveStyle(value) }
    fun setLyricLine(value: Boolean) = viewModelScope.launch { repo.setLyricLine(value) }

    /** What plays behind Now Playing: off, the eagle, or a clip he picked from the phone. */
    fun setLiveBackground(value: com.seven.play7.ui.components.LiveBackground) =
        viewModelScope.launch { repo.setLiveBackground(value.stored) }
    fun setFontScale(value: Float) = viewModelScope.launch { repo.setFontScale(value) }
    fun setPlaybackSpeed(value: Float) = viewModelScope.launch { repo.setPlaybackSpeed(value) }
    fun setIgnoreShortClips(value: Boolean) = viewModelScope.launch { repo.setIgnoreShortClips(value) }

    /** The folders the system picker handed back. Empty means scan everything. */
    fun setScanFolders(uris: Set<String>) = viewModelScope.launch { repo.setScanFolders(uris) }

    /** Puts every removed song back in the library index. Their files were never touched. */
    fun restoreRemovedSongs() = viewModelScope.launch { repo.setHiddenTracks(emptySet()) }
    fun setEqEnabled(value: Boolean) = viewModelScope.launch { repo.setEqEnabled(value) }
    fun setEqPreset(value: String) = viewModelScope.launch { repo.setEqPreset(value) }
    fun setEqBands(value: List<Int>) = viewModelScope.launch { repo.setEqBands(value) }
    fun setPreamp(value: Int) = viewModelScope.launch { repo.setPreamp(value) }
    fun setBassBoost(value: Int) = viewModelScope.launch { repo.setBassBoost(value) }
    fun setVirtualizer(value: Boolean) = viewModelScope.launch { repo.setVirtualizer(value) }
    fun setLoudness(value: Boolean) = viewModelScope.launch { repo.setLoudness(value) }
    fun setBalance(value: Float) = viewModelScope.launch { repo.setBalance(value) }
    fun setGapless(value: Boolean) = viewModelScope.launch { repo.setGapless(value) }

    /** How long tracks blend into each other. 0 is off. */
    fun setCrossfadeSeconds(value: Int) = viewModelScope.launch { repo.setCrossfadeSeconds(value) }
}
