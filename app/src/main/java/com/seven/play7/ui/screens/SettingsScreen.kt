package com.seven.play7.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.material.icons.rounded.GraphicEq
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

@Composable
fun SettingsScreen(nav: NavHostController) {
    val context = LocalContext.current
    val vm: SettingsViewModel = hiltViewModel()
    val settings by vm.settings.collectAsStateWithLifecycle()
    var showSpeed by remember { mutableStateOf(false) }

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
    )

    if (showSpeed) {
        AlertDialog(
            onDismissRequest = { showSpeed = false },
            title = { Text("Playback speed") },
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
                            },
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSpeed = false }) { Text("Close") } },
        )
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
) {
    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(
                title = "Settings",
                onBack = onBack,
                trailing = { IconCircle(Icons.Rounded.Search, onClick = onSearch) },
            )
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                SectionHeader("General")
                GlassCard(Modifier.fillMaxWidth(), radius = 22.dp) {
                    Column {
                        SettingRow(Icons.Rounded.Palette, "Appearance", "Theme, Style, UI", onClick = onAppearance)
                        SettingRow(Icons.Rounded.PlayCircle, "Playback", "Controls, Behaviour", onClick = onPlayback)
                        SettingRow(Icons.Rounded.GraphicEq, "Audio", "Effects, Output", onClick = onAudio)
                    }
                }
                Spacer(Modifier.height(12.dp))
                SectionHeader("Advanced")
                GlassCard(Modifier.fillMaxWidth(), radius = 22.dp) {
                    Column {
                        SettingRow(Icons.Rounded.Equalizer, "Audio Engine", "Equalizer, Gapless", onClick = onEngine)
                        SettingRow(Icons.Rounded.Security, "Permissions", "Storage, Notifications", onClick = onPermissions)
                        SettingRow(Icons.Rounded.Bedtime, "Sleep Timer", "Stop playback later", onClick = onSleepTimer)
                    }
                }
                Spacer(Modifier.height(12.dp))
                SectionHeader("About")
                GlassCard(Modifier.fillMaxWidth(), radius = 22.dp) {
                    Column {
                        SettingRow(Icons.Rounded.Info, "About App", "Version $versionName", onClick = onAbout)
                        SettingRow(
                            Icons.Rounded.Speed,
                            "Gapless playback",
                            if (settings.gapless) "On" else "Off",
                            trailing = { AuroraSwitch(settings.gapless, onGapless) },
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
