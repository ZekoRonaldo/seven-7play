package com.seven.play7.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.seven.play7.ui.theme.AuroraThemeName
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("seven_settings")

data class AppSettings(
    val theme: AuroraThemeName = AuroraThemeName.AURORA,
    val accentIndex: Int = 1,
    val blurEffect: Boolean = true,
    val dynamicColor: Boolean = false,
    val showAlbumArt: Boolean = true,
    val roundedCorners: Boolean = true,
    // Which shape the visualiser draws. 0 is the landscape from the mockups, the default.
    val waveStyle: Int = 0,
    // The synced lyric line above the visualiser on the playing screen. On unless he turns
    // it off, because it is part of the screen he asked for.
    val lyricLine: Boolean = true,
    // What plays behind the artwork on Now Playing: "off", "eagle", or "picked:<uri>".
    // On with the eagle unless he changes it.
    val liveBackground: String = com.seven.play7.ui.components.LiveBackground.DEFAULT.stored,
    val fontScale: Float = 1f,
    val sortOrder: SortOrder = SortOrder.TITLE_ASC,
    val ignoreShortClips: Boolean = true,
    val ignoredFolders: Set<String> = emptySet(),
    // The folders he picked with the system picker, as the tree URIs it hands back. Empty
    // means "scan everything", so a fresh install still finds his music.
    val scanFolders: Set<String> = emptySet(),
    // Songs he took out of the library. Their files are never touched; the library index
    // just stops listing them until he restores them.
    val hiddenTracks: Set<Long> = emptySet(),
    val playbackSpeed: Float = 1f,
    val eqEnabled: Boolean = false,
    val eqPreset: String = "Custom",
    val eqBands: List<Int> = listOf(0, 0, 0, 0, 0),
    val preamp: Int = 0,
    val bassBoost: Int = 0,
    val virtualizer: Boolean = false,
    val loudnessEnhancer: Boolean = false,
    val balance: Float = 0f,
    val lastTrackId: Long = -1L,
    val lastPositionMs: Long = 0L,
    val lastQueue: List<Long> = emptyList(),
    val shuffle: Boolean = false,
    val repeatMode: Int = 0,
    val gapless: Boolean = true,
    // How long one track blends into the next, in seconds. 0 is off, and off means the player
    // behaves exactly as it does today, gapless and untouched.
    val crossfadeSeconds: Int = 0,
)

@Singleton
class SettingsRepository @Inject constructor(@ApplicationContext private val context: Context) {

    private object Keys {
        val theme = stringPreferencesKey("theme")
        val accent = intPreferencesKey("accent")
        val blur = booleanPreferencesKey("blur")
        val dynamic = booleanPreferencesKey("dynamic_color")
        val albumArt = booleanPreferencesKey("show_album_art")
        val rounded = booleanPreferencesKey("rounded")
        val waveStyle = intPreferencesKey("wave_style")
        val lyricLine = booleanPreferencesKey("lyric_line")
        val liveBackground = stringPreferencesKey("live_background")
        val fontScale = floatPreferencesKey("font_scale")
        val sort = stringPreferencesKey("sort")
        val ignoreShort = booleanPreferencesKey("ignore_short")
        val ignoredFolders = stringPreferencesKey("ignored_folders")
        val scanFolders = stringPreferencesKey("scan_folders")
        val hiddenTracks = stringPreferencesKey("hidden_tracks")
        val speed = floatPreferencesKey("speed")
        val eqEnabled = booleanPreferencesKey("eq_enabled")
        val eqPreset = stringPreferencesKey("eq_preset")
        val eqBands = stringPreferencesKey("eq_bands")
        val preamp = intPreferencesKey("preamp")
        val bass = intPreferencesKey("bass")
        val virtualizer = booleanPreferencesKey("virtualizer")
        val loudness = booleanPreferencesKey("loudness")
        val balance = floatPreferencesKey("balance")
        val lastTrack = longPreferencesKey("last_track")
        val lastPosition = longPreferencesKey("last_position")
        val lastQueue = stringPreferencesKey("last_queue")
        val shuffle = booleanPreferencesKey("shuffle")
        val repeat = intPreferencesKey("repeat")
        val gapless = booleanPreferencesKey("gapless")
        val crossfade = intPreferencesKey("crossfade")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            theme = runCatching { AuroraThemeName.valueOf(p[Keys.theme] ?: "") }.getOrDefault(AuroraThemeName.AURORA),
            accentIndex = p[Keys.accent] ?: 1,
            blurEffect = p[Keys.blur] ?: true,
            dynamicColor = p[Keys.dynamic] ?: false,
            showAlbumArt = p[Keys.albumArt] ?: true,
            roundedCorners = p[Keys.rounded] ?: true,
            waveStyle = p[Keys.waveStyle] ?: 0,
            lyricLine = p[Keys.lyricLine] ?: true,
            liveBackground = p[Keys.liveBackground]
                ?: com.seven.play7.ui.components.LiveBackground.DEFAULT.stored,
            fontScale = p[Keys.fontScale] ?: 1f,
            sortOrder = runCatching { SortOrder.valueOf(p[Keys.sort] ?: "") }.getOrDefault(SortOrder.TITLE_ASC),
            ignoreShortClips = p[Keys.ignoreShort] ?: true,
            ignoredFolders = p[Keys.ignoredFolders]?.split('\n')?.filter { it.isNotBlank() }?.toSet() ?: emptySet(),
            scanFolders = p[Keys.scanFolders]?.split('\n')?.filter { it.isNotBlank() }?.toSet() ?: emptySet(),
            hiddenTracks = p[Keys.hiddenTracks]?.split(',')?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet(),
            playbackSpeed = p[Keys.speed] ?: 1f,
            eqEnabled = p[Keys.eqEnabled] ?: false,
            eqPreset = p[Keys.eqPreset] ?: "Custom",
            eqBands = p[Keys.eqBands]?.split(',')?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 5 }
                ?: listOf(0, 0, 0, 0, 0),
            preamp = p[Keys.preamp] ?: 0,
            bassBoost = p[Keys.bass] ?: 0,
            virtualizer = p[Keys.virtualizer] ?: false,
            loudnessEnhancer = p[Keys.loudness] ?: false,
            balance = p[Keys.balance] ?: 0f,
            lastTrackId = p[Keys.lastTrack] ?: -1L,
            lastPositionMs = p[Keys.lastPosition] ?: 0L,
            lastQueue = p[Keys.lastQueue]?.split(',')?.mapNotNull { it.toLongOrNull() } ?: emptyList(),
            shuffle = p[Keys.shuffle] ?: false,
            repeatMode = p[Keys.repeat] ?: 0,
            gapless = p[Keys.gapless] ?: true,
            crossfadeSeconds = (p[Keys.crossfade] ?: 0).coerceIn(0, 12),
        )
    }

    suspend fun setTheme(value: AuroraThemeName) = edit { it[Keys.theme] = value.name }
    suspend fun setAccent(value: Int) = edit { it[Keys.accent] = value }
    suspend fun setBlur(value: Boolean) = edit { it[Keys.blur] = value }
    suspend fun setDynamicColor(value: Boolean) = edit { it[Keys.dynamic] = value }
    suspend fun setShowAlbumArt(value: Boolean) = edit { it[Keys.albumArt] = value }
    suspend fun setRoundedCorners(value: Boolean) = edit { it[Keys.rounded] = value }
    suspend fun setWaveStyle(value: Int) = edit { it[Keys.waveStyle] = value }
    suspend fun setLyricLine(value: Boolean) = edit { it[Keys.lyricLine] = value }
    suspend fun setLiveBackground(value: String) = edit { it[Keys.liveBackground] = value }
    suspend fun setFontScale(value: Float) = edit { it[Keys.fontScale] = value }
    suspend fun setSortOrder(value: SortOrder) = edit { it[Keys.sort] = value.name }
    suspend fun setIgnoreShortClips(value: Boolean) = edit { it[Keys.ignoreShort] = value }
    suspend fun setIgnoredFolders(value: Set<String>) = edit { it[Keys.ignoredFolders] = value.joinToString("\n") }
    suspend fun setScanFolders(value: Set<String>) = edit { it[Keys.scanFolders] = value.joinToString("\n") }
    suspend fun setHiddenTracks(value: Set<Long>) = edit { it[Keys.hiddenTracks] = value.joinToString(",") }
    suspend fun setPlaybackSpeed(value: Float) = edit { it[Keys.speed] = value }
    suspend fun setEqEnabled(value: Boolean) = edit { it[Keys.eqEnabled] = value }
    suspend fun setEqPreset(value: String) = edit { it[Keys.eqPreset] = value }
    suspend fun setEqBands(value: List<Int>) = edit { it[Keys.eqBands] = value.joinToString(",") }
    suspend fun setPreamp(value: Int) = edit { it[Keys.preamp] = value }
    suspend fun setBassBoost(value: Int) = edit { it[Keys.bass] = value }
    suspend fun setVirtualizer(value: Boolean) = edit { it[Keys.virtualizer] = value }
    suspend fun setLoudness(value: Boolean) = edit { it[Keys.loudness] = value }
    suspend fun setBalance(value: Float) = edit { it[Keys.balance] = value }
    suspend fun setGapless(value: Boolean) = edit { it[Keys.gapless] = value }
    suspend fun setCrossfadeSeconds(value: Int) = edit { it[Keys.crossfade] = value.coerceIn(0, 12) }
    suspend fun saveSession(trackId: Long, positionMs: Long, queue: List<Long>, shuffle: Boolean, repeatMode: Int) = edit {
        it[Keys.lastTrack] = trackId
        it[Keys.lastPosition] = positionMs
        it[Keys.lastQueue] = queue.joinToString(",")
        it[Keys.shuffle] = shuffle
        it[Keys.repeat] = repeatMode
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.dataStore.edit(block)
    }
}
