package com.seven.play7.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.seven.play7.nav.Routes
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.GlassCard
import com.seven.play7.ui.components.NavTab
import com.seven.play7.ui.components.SettingRow
import com.seven.play7.ui.components.SectionHeader
import com.seven.play7.ui.theme.AuroraTheme

@Composable
fun MoreScreen(nav: NavHostController, onOpenPlayer: () -> Unit) {
    MoreContent(
        onSettings = { nav.navigate(Routes.SETTINGS) },
        onPlaylists = { nav.navigate(Routes.PLAYLISTS) },
        onQueue = { nav.navigate(Routes.QUEUE) },
        onFolders = { nav.navigate(Routes.FOLDERS) },
        onEqualizer = { nav.navigate(Routes.EQUALIZER) },
        onEffects = { nav.navigate(Routes.EFFECTS) },
        onSleepTimer = { nav.navigate(Routes.SLEEP_TIMER) },
        onAppearance = { nav.navigate(Routes.APPEARANCE) },
        onAbout = { nav.navigate(Routes.ABOUT) },
        onLibrary = { nav.navigate(Routes.LIBRARY) },
    )
}

@Composable
fun MoreContent(
    onSettings: () -> Unit,
    onPlaylists: () -> Unit,
    onQueue: () -> Unit,
    onFolders: () -> Unit,
    onEqualizer: () -> Unit,
    onEffects: () -> Unit,
    onSleepTimer: () -> Unit,
    onAppearance: () -> Unit,
    onAbout: () -> Unit,
    onLibrary: () -> Unit,
) {
    val c = AuroraTheme.colors
    AuroraBackground {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Text(
                "More",
                color = c.textPrimary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 16.dp),
            )
            GlassCard(Modifier.fillMaxWidth(), radius = 22.dp) {
                Column {
                    SettingRow(Icons.Rounded.Settings, "Settings", "Theme, scanning, playback", onClick = onSettings)
                    SettingRow(Icons.Rounded.PlaylistPlay, "Playlists", "Create and manage", onClick = onPlaylists)
                    SettingRow(Icons.Rounded.QueueMusic, "Queue", "Up next", onClick = onQueue)
                    SettingRow(Icons.Rounded.Folder, "Folders", "Browse by folder", onClick = onFolders)
                }
            }
            Spacer(Modifier.height(14.dp))
            GlassCard(Modifier.fillMaxWidth(), radius = 22.dp) {
                Column {
                    SettingRow(Icons.Rounded.Equalizer, "Equalizer", "Presets and bands", onClick = onEqualizer)
                    SettingRow(Icons.Rounded.GraphicEq, "Audio Effects", "Surround, bass, balance", onClick = onEffects)
                    SettingRow(Icons.Rounded.Bedtime, "Sleep Timer", "Stop playback later", onClick = onSleepTimer)
                    SettingRow(Icons.Rounded.Palette, "Appearance", "Themes and accents", onClick = onAppearance)
                }
            }
            Spacer(Modifier.height(14.dp))
            GlassCard(Modifier.fillMaxWidth(), radius = 22.dp) {
                Column {
                    SettingRow(Icons.Rounded.Info, "About", "SEVEN 7PLAY", onClick = onAbout)
                    SettingRow(Icons.Rounded.LibraryMusic, "Library", "Songs, albums, artists", onClick = onLibrary)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
