package com.seven.play7.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraSlider
import com.seven.play7.ui.components.AuroraSwitch
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.components.GlassCard
import com.seven.play7.ui.components.LiveBackground
import com.seven.play7.ui.components.LiveBackgroundSheet
import com.seven.play7.ui.components.PillButton
import com.seven.play7.ui.components.SectionHeader
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.theme.AuroraThemeName
import com.seven.play7.ui.theme.Tokens
import com.seven.play7.ui.viewmodel.SettingsViewModel
import com.seven.play7.R

@Composable
fun AppearanceScreen(nav: NavHostController) {
    val vm: SettingsViewModel = hiltViewModel()
    val settings by vm.settings.collectAsStateWithLifecycle()
    var tab by remember { mutableStateOf(0) }

    AppearanceContent(
        settings = settings,
        tab = tab,
        onTabChange = { tab = it },
        onBack = { nav.popBackStack() },
        onTheme = { vm.setTheme(it) },
        onAccent = { vm.setAccent(it) },
        onBlur = { vm.setBlur(it) },
        onDynamicColor = { vm.setDynamicColor(it) },
        onShowAlbumArt = { vm.setShowAlbumArt(it) },
        onWaveStyle = { vm.setWaveStyle(it) },
        onLyricLine = { vm.setLyricLine(it) },
        onLiveBackground = { vm.setLiveBackground(it) },
        onRoundedCorners = { vm.setRoundedCorners(it) },
        onFontScale = { vm.setFontScale(it) },
    )
}

@Composable
fun AppearanceContent(
    settings: com.seven.play7.data.AppSettings,
    tab: Int,
    onTabChange: (Int) -> Unit,
    onBack: () -> Unit,
    onTheme: (AuroraThemeName) -> Unit,
    onAccent: (Int) -> Unit,
    onBlur: (Boolean) -> Unit,
    onDynamicColor: (Boolean) -> Unit,
    onShowAlbumArt: (Boolean) -> Unit,
    onWaveStyle: (Int) -> Unit,
    onLyricLine: (Boolean) -> Unit,
    onRoundedCorners: (Boolean) -> Unit,
    onFontScale: (Float) -> Unit,
    onLiveBackground: (LiveBackground) -> Unit = {},
) {
    val c = AuroraTheme.colors
    var showStyles by remember { mutableStateOf(false) }
    var showLiveBackground by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val liveBackground = com.seven.play7.ui.components.LiveBackground.parse(settings.liveBackground)
    // The system picker, not a storage permission: the clip is a document the phone hands
    // back, and the read grant is kept so the choice survives a reboot.
    val pickClip = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            onLiveBackground(LiveBackground.Picked(uri.toString()))
        }
    }
    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            // The crop draws a faint three-dot in this bar. Nothing on this screen belongs
            // behind it, and an icon that opens nothing is worse than no icon, so it is not
            // drawn at all rather than given an invented menu.
            AuroraTopBar(
                title = stringResource(R.string.appearance),
                onBack = onBack,
            )
            // One segmented control, the way the design draws it, not two loose pills.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(26.dp)).background(c.cardFill).padding(4.dp),
            ) {
                listOf(stringResource(R.string.themes), stringResource(R.string.customization)).forEachIndexed { index, label ->
                    val selected = tab == index
                    Column(
                        Modifier.weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (selected) Color.White.copy(alpha = 0.85f) else Color.Transparent)
                            .clickable { onTabChange(index) }
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            label,
                            color = if (selected) c.textPrimary else c.textSecondary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            Modifier.height(2.dp).width(30.dp)
                                .background(if (selected) c.accent else Color.Transparent, RoundedCornerShape(1.dp)),
                        )
                    }
                }
            }
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
                if (tab == 0) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ThemeCard(stringResource(R.string.theme_aurora), listOf(Color(0xFF8FC7FF), Color(0xFFB48CFF), Color(0xFFFF8FD0)), settings.theme == AuroraThemeName.AURORA, Modifier.weight(1f)) {
                            onTheme(AuroraThemeName.AURORA)
                        }
                        ThemeCard(stringResource(R.string.theme_dark_neon), listOf(Color(0xFF1B0B3A), Color(0xFF7B2BFF), Color(0xFF00E5FF)), settings.theme == AuroraThemeName.DARK_NEON, Modifier.weight(1f)) {
                            onTheme(AuroraThemeName.DARK_NEON)
                        }
                        ThemeCard(stringResource(R.string.theme_sunset), listOf(Color(0xFFFF8A5B), Color(0xFFFF5F6D), Color(0xFF7A2E5C)), settings.theme == AuroraThemeName.SUNSET, Modifier.weight(1f)) {
                            onTheme(AuroraThemeName.SUNSET)
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    SectionHeader(stringResource(R.string.accent_color))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Tokens.accentSwatches.forEachIndexed { index, color ->
                            Box(
                                Modifier.size(44.dp).clip(CircleShape).background(color).clickable { onAccent(index) },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (settings.accentIndex == index) {
                                    Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                // The design sets these straight on the background, without a card around them.
                ToggleRow(stringResource(R.string.blur_effect), settings.blurEffect, onBlur)
                ToggleRow(stringResource(R.string.dynamic_color), settings.dynamicColor, onDynamicColor)
                ToggleRow(stringResource(R.string.show_album_art), settings.showAlbumArt, onShowAlbumArt)
                // What moves behind the artwork on the playing screen. The row shows the
                // choice, so it reads without opening the sheet.
                ValueRow(
                    stringResource(R.string.live_background),
                    liveBackground.pickedFileName ?: stringResource(liveBackground.labelRes),
                ) { showLiveBackground = true }
                // The visualiser and its lyric line live here, next to the other two things
                // that change how the playing screen looks. The row shows the style that is
                // set, so he can read it without opening the sheet.
                ValueRow(
                    stringResource(R.string.visualiser),
                    stringResource(com.seven.play7.ui.components.WaveStyle.of(settings.waveStyle).labelRes),
                ) { showStyles = true }
                ToggleRow(stringResource(R.string.lyric_line_on_now_playing), settings.lyricLine, onLyricLine)
                ToggleRow(stringResource(R.string.rounded_corners), settings.roundedCorners, onRoundedCorners)
                Spacer(Modifier.height(18.dp))
                SectionHeader(stringResource(R.string.font_size))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.a), color = c.textPrimary, style = MaterialTheme.typography.titleMedium)
                    AuroraSlider(
                        value = settings.fontScale,
                        onValueChange = onFontScale,
                        range = 0.85f..1.3f,
                        modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                    )
                    Text(stringResource(R.string.a), color = c.textPrimary, style = MaterialTheme.typography.headlineMedium)
                }
                Spacer(Modifier.height(30.dp))
            }
        }
        // The sheet sits in the screen itself rather than in a separate dialog window, so it
        // draws in the same frame and the same render as the row that opens it.
        if (showLiveBackground) {
            Box(
                Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { showLiveBackground = false }
            )
            LiveBackgroundSheet(
                selected = liveBackground,
                onSelect = {
                    onLiveBackground(it)
                    showLiveBackground = false
                },
                onPickFromPhone = {
                    showLiveBackground = false
                    pickClip.launch(arrayOf("video/*"))
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
        if (showStyles) {
            Box(
                Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { showStyles = false }
            )
            WaveStyleSheet(
                selected = settings.waveStyle,
                levels = null,
                onSelect = {
                    onWaveStyle(it)
                    showStyles = false
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun ValueRow(label: String, value: String, onClick: () -> Unit) {
    val c = AuroraTheme.colors
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = c.textPrimary, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Text(value, color = c.textSecondary, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.width(6.dp))
        Icon(
            Icons.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = c.textSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = AuroraTheme.colors
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = c.textPrimary, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        AuroraSwitch(checked, onChange)
    }
}

@Composable
private fun ThemeCard(
    label: String,
    colors: List<Color>,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val c = AuroraTheme.colors
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(colors))
                .then(if (selected) Modifier.border(2.dp, c.accent, RoundedCornerShape(18.dp)) else Modifier)
                .clickable(onClick = onClick)
        )
        Spacer(Modifier.height(6.dp))
        Text(label, color = c.textPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}
