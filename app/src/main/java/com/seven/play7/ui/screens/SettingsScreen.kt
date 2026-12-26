package com.seven.play7.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.BuildConfig
import com.seven.play7.data.AppSettings
import com.seven.play7.nav.Routes
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraSwitch
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.components.GlassCard
import com.seven.play7.ui.components.IconCircle
import com.seven.play7.ui.components.PillButton
import com.seven.play7.ui.components.SectionHeader
import com.seven.play7.ui.components.SettingRow
import com.seven.play7.ui.viewmodel.SettingsViewModel
import com.seven.play7.R
import com.seven.play7.ui.theme.SevenIcons

@Composable
fun SettingsScreen(nav: NavHostController) {
    val context = LocalContext.current
    val vm: SettingsViewModel = hiltViewModel()
    val settings by vm.settings.collectAsStateWithLifecycle()
    var showSpeed by remember { mutableStateOf(false) }
    var showFolders by remember { mutableStateOf(false) }
    val libraryVm: com.seven.play7.ui.viewmodel.LibraryViewModel = hiltViewModel()
    val allFolders by libraryVm.allFolders.collectAsStateWithLifecycle()
    // The system folder picker. The grant is kept, so a chosen folder still works after a
    // restart; the library rescans on the way back to it.
    val folderPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            vm.setScanFolders(settings.scanFolders + uri.toString())
        }
    }

    SettingsContent(
        settings = settings,
        versionName = BuildConfig.VERSION_NAME,
        onBack = { nav.popBackStack() },
        onSearch = { nav.navigate(Routes.SEARCH) },
        onAppearance = { nav.navigate(Routes.APPEARANCE) },
        onPlayback = { showSpeed = true },
        onAudio = { nav.navigate(Routes.EFFECTS) },
        onEngine = { nav.navigate(Routes.EQUALIZER) },
        onPermissions = {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = android.net.Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
        },
        onSleepTimer = { nav.navigate(Routes.SLEEP_TIMER) },
        onAbout = { nav.navigate(Routes.ABOUT) },
        onGapless = { vm.setGapless(it) },
        onIgnoreShortClips = { vm.setIgnoreShortClips(it) },
        onExcludedFolders = { showFolders = true },
        onPickFolders = { runCatching { folderPicker.launch(null) } },
        onScanEverything = { vm.setScanFolders(emptySet()) },
        onRestoreRemovedSongs = { vm.restoreRemovedSongs() },
    )

    if (showFolders) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showFolders = false },
            title = { Text(stringResource(R.string.excluded_folders)) },
            text = {
                Column(Modifier.heightIn(max = 340.dp).verticalScroll(rememberScrollState())) {
                    if (allFolders.isEmpty()) {
                        Text(stringResource(R.string.no_folders_found_yet_scan_your_library_f))
                    }
                    allFolders.forEach { folder ->
                        val excluded = folder.path in settings.ignoredFolders
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(folder.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    pluralStringResource(R.plurals.song_count_plain, folder.trackCount, folder.trackCount),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            AuroraSwitch(
                                checked = excluded,
                                onCheckedChange = { libraryVm.setFolderExcluded(folder.path, it) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFolders = false }) { Text(stringResource(R.string.done)) }
            }
        )
    }

    if (showSpeed) {
        AlertDialog(
            onDismissRequest = { showSpeed = false },
            title = { Text(stringResource(R.string.playback_speed)) },
            text = {
                Column {
                    listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).forEach { speed ->
                        PillButton(
                            text = "${speed}x",
                            selected = settings.playbackSpeed == speed,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            onClick = {
                                vm.setPlaybackSpeed(speed)
                                showSpeed = false
                            }
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSpeed = false }) { Text(stringResource(R.string.close)) } }
        )
    }
}

/** One row per card, the way the design sets them out. */
@Composable
fun SettingCard(content: @Composable () -> Unit) {
    GlassCard(Modifier.fillMaxWidth().padding(vertical = 4.dp), radius = 22.dp) {
        Column { content() }
    }
}

@Composable
fun SettingsContent(
    settings: AppSettings,
    versionName: String,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onAppearance: () -> Unit,
    onPlayback: () -> Unit,
    onAudio: () -> Unit,
    onEngine: () -> Unit,
    onPermissions: () -> Unit,
    onSleepTimer: () -> Unit,
    onAbout: () -> Unit,
    onGapless: (Boolean) -> Unit,
    onIgnoreShortClips: (Boolean) -> Unit,
    onExcludedFolders: () -> Unit,
    // The folder picker: opens the system chooser, and the pair of actions under it.
    onPickFolders: () -> Unit = {},
    onScanEverything: () -> Unit = {},
    onRestoreRemovedSongs: () -> Unit = {},
) {
    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(
                title = stringResource(R.string.settings),
                onBack = onBack,
                trailing = { IconCircle(Icons.Rounded.Search, onClick = onSearch) }
            )
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                SectionHeader(stringResource(R.string.general))
                SettingCard { SettingRow(SevenIcons.Appearance, stringResource(R.string.appearance), stringResource(R.string.theme_style_ui), onClick = onAppearance) }
                SettingCard { SettingRow(SevenIcons.Playback, stringResource(R.string.playback), stringResource(R.string.controls_behavior), onClick = onPlayback) }
                SettingCard { SettingRow(SevenIcons.AudioEffects, stringResource(R.string.audio), stringResource(R.string.effects_output), onClick = onAudio) }
                Spacer(Modifier.height(12.dp))
                SectionHeader(stringResource(R.string.advanced))
                SettingCard { SettingRow(SevenIcons.Equalizer, stringResource(R.string.audio_engine), stringResource(R.string.hi_res_gain), onClick = onEngine) }
                SettingCard { SettingRow(SevenIcons.Permissions, stringResource(R.string.permissions), stringResource(R.string.storage_notifications), onClick = onPermissions) }
                SettingCard { SettingRow(SevenIcons.SleepTimer, stringResource(R.string.sleep_timer), stringResource(R.string.stop_playback_later), onClick = onSleepTimer) }
                Spacer(Modifier.height(12.dp))
                SectionHeader(stringResource(R.string.scanning))
                SettingCard {
                    SettingRow(SevenIcons.ShortClips, stringResource(R.string.ignore_short_clips), stringResource(R.string.skip_anything_under_30_seconds),
                        trailing = { AuroraSwitch(settings.ignoreShortClips, onIgnoreShortClips) }
                    )
                }
                SettingCard {
                    SettingRow(
                        SevenIcons.Folders,
                        stringResource(R.string.folders_to_scan),
                        if (settings.scanFolders.isEmpty()) stringResource(R.string.all_folders)
                        else pluralStringResource(R.plurals.folder_count, settings.scanFolders.size, settings.scanFolders.size),
                        onClick = onPickFolders
                    )
                }
                if (settings.scanFolders.isNotEmpty()) {
                    SettingCard {
                        SettingRow(
                            SevenIcons.Library,
                            stringResource(R.string.scan_everything),
                            stringResource(R.string.all_folders),
                            onClick = onScanEverything
                        )
                    }
                }
                if (settings.hiddenTracks.isNotEmpty()) {
                    SettingCard {
                        SettingRow(
                            SevenIcons.Queue,
                            stringResource(R.string.restore_removed_songs),
                            pluralStringResource(R.plurals.hidden_song_count, settings.hiddenTracks.size, settings.hiddenTracks.size),
                            onClick = onRestoreRemovedSongs
                        )
                    }
                }
                SettingCard {
                    SettingRow(
                        // Its own tile: the row above is also about folders, and two identical
                        // tiles stacked read as a mistake.
                        SevenIcons.Gapless,
                        stringResource(R.string.excluded_folders),
                        if (settings.ignoredFolders.isEmpty()) stringResource(R.string.none_excluded)
                        else stringResource(R.string.n_excluded, settings.ignoredFolders.size),
                        onClick = onExcludedFolders
                    )
                }
                Spacer(Modifier.height(12.dp))
                SectionHeader(stringResource(R.string.about))
                SettingCard {
                    SettingRow(
                        SevenIcons.About,
                        stringResource(R.string.about_app),
                        stringResource(R.string.version_label, versionName),
                        onClick = onAbout
                    )
                }
                SettingCard {
                    SettingRow(
                        SevenIcons.Gapless,
                        stringResource(R.string.gapless_playback),
                        stringResource(if (settings.gapless) R.string.on else R.string.off),
                        trailing = { AuroraSwitch(settings.gapless, onGapless) }
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
