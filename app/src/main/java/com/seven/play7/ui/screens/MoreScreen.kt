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
import com.seven.play7.ui.components.GlassCard
import com.seven.play7.ui.components.NavTab
import com.seven.play7.ui.components.SettingRow
import com.seven.play7.ui.components.SectionHeader
import com.seven.play7.ui.theme.AuroraTheme

@Composable
fun MoreScreen(nav: NavHostController, onOpenPlayer: () -> Unit) {
    val c = AuroraTheme.colors
    AuroraScaffold(nav = nav, selectedTab = NavTab.MORE, miniPlayer = { MiniPlayerHost(onOpen = onOpenPlayer) }) {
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
                    SettingRow(Icons.Rounded.Settings, "Settings", "Theme, scanning, playback") { nav.navigate(Routes.SETTINGS) }
                    SettingRow(Icons.Rounded.PlaylistPlay, "Playlists", "Create and manage") { nav.navigate(Routes.PLAYLISTS) }
                    SettingRow(Icons.Rounded.QueueMusic, "Queue", "Up next") { nav.navigate(Routes.QUEUE) }
                    SettingRow(Icons.Rounded.Folder, "Folders", "Browse by folder") { nav.navigate(Routes.FOLDERS) }
                }
            }
            Spacer(Modifier.height(14.dp))
            GlassCard(Modifier.fillMaxWidth(), radius = 22.dp) {
                Column {
                    SettingRow(Icons.Rounded.Equalizer, "Equalizer", "Presets and bands") { nav.navigate(Routes.EQUALIZER) }
                    SettingRow(Icons.Rounded.GraphicEq, "Audio Effects", "Surround, bass, balance") { nav.navigate(Routes.EFFECTS) }
                    SettingRow(Icons.Rounded.Bedtime, "Sleep Timer", "Stop playback later") { nav.navigate(Routes.SLEEP_TIMER) }
                    SettingRow(Icons.Rounded.Palette, "Appearance", "Themes and accents") { nav.navigate(Routes.APPEARANCE) }
                }
            }
            Spacer(Modifier.height(14.dp))
            GlassCard(Modifier.fillMaxWidth(), radius = 22.dp) {
                Column {
                    SettingRow(Icons.Rounded.Info, "About", "SEVEN 7PLAY") { nav.navigate(Routes.ABOUT) }
                    SettingRow(Icons.Rounded.LibraryMusic, "Library", "Songs, albums, artists") { nav.navigate(Routes.LIBRARY) }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
