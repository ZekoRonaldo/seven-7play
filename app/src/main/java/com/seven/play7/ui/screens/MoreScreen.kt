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
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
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
import com.seven.play7.ui.theme.SevenIcons
import com.seven.play7.R

@Composable
fun MoreScreen(nav: NavHostController, onOpenPlayer: () -> Unit) {
    AuroraScaffold(nav = nav, selectedTab = NavTab.MORE) {
        MoreContent(
            onSettings = { nav.navigate(Routes.SETTINGS) },
            onQueue = { nav.navigate(Routes.QUEUE) },
            onFolders = { nav.navigate(Routes.FOLDERS) },
            onEqualizer = { nav.navigate(Routes.EQUALIZER) },
            onEffects = { nav.navigate(Routes.EFFECTS) },
            onSleepTimer = { nav.navigate(Routes.SLEEP_TIMER) },
            onAppearance = { nav.navigate(Routes.APPEARANCE) },
            onAbout = { nav.navigate(Routes.ABOUT) },
            onLibrary = { nav.navigate(Routes.LIBRARY) }
        )
    }
}

@Composable
fun MoreContent(
    onSettings: () -> Unit,
    onQueue: () -> Unit,
    onFolders: () -> Unit,
    onEqualizer: () -> Unit,
    onEffects: () -> Unit,
    onSleepTimer: () -> Unit,
    onAppearance: () -> Unit,
    onAbout: () -> Unit,
    onLibrary: () -> Unit
) {
    val c = AuroraTheme.colors
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Text(stringResource(R.string.more),
                color = c.textPrimary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 16.dp)
            )
            SettingCard { SettingRow(SevenIcons.Settings, stringResource(R.string.settings), stringResource(R.string.theme_scanning_playback), onClick = onSettings) }
            SettingCard { SettingRow(SevenIcons.Queue, stringResource(R.string.queue), stringResource(R.string.up_next), onClick = onQueue) }
            SettingCard { SettingRow(SevenIcons.Folders, stringResource(R.string.folders), stringResource(R.string.browse_by_folder), onClick = onFolders) }
            Spacer(Modifier.height(14.dp))
            SettingCard { SettingRow(SevenIcons.Equalizer, stringResource(R.string.equalizer), stringResource(R.string.presets_and_bands), onClick = onEqualizer) }
            SettingCard { SettingRow(SevenIcons.AudioEffects, stringResource(R.string.audio_effects), stringResource(R.string.surround_bass_balance), onClick = onEffects) }
            SettingCard { SettingRow(SevenIcons.SleepTimer, stringResource(R.string.sleep_timer), stringResource(R.string.stop_playback_later), onClick = onSleepTimer) }
            SettingCard { SettingRow(SevenIcons.Appearance, stringResource(R.string.appearance), stringResource(R.string.themes_and_accents), onClick = onAppearance) }
            Spacer(Modifier.height(14.dp))
            SettingCard { SettingRow(SevenIcons.About, stringResource(R.string.about), stringResource(R.string.seven_7play), onClick = onAbout) }
            SettingCard { SettingRow(SevenIcons.Library, stringResource(R.string.library), stringResource(R.string.songs_albums_artists), onClick = onLibrary) }
            Spacer(Modifier.height(20.dp))
    }
}
