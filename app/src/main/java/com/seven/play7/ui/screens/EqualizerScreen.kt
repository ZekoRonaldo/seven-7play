package com.seven.play7.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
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
import com.seven.play7.ui.components.PillButton
import com.seven.play7.ui.components.WaveField
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.viewmodel.EffectsViewModel
import com.seven.play7.R

@Composable
fun EqualizerScreen(nav: NavHostController) {
    val vm: EffectsViewModel = hiltViewModel()
    val state by vm.effects.state.collectAsStateWithLifecycle()
    var menuOpen by remember { mutableStateOf(false) }

    EqualizerContent(
        state = state,
        menuOpen = menuOpen,
        onMenuOpen = { menuOpen = it },
        onBack = { nav.popBackStack() },
        onEnabled = { vm.effects.setEnabled(it) },
        onPreset = { vm.effects.applyPreset(it) },
        onBand = { index, value -> vm.effects.setBand(index, value) },
        onPreamp = { vm.effects.setPreamp(it) },
    )
}

@Composable
fun EqualizerContent(
    state: com.seven.play7.playback.EffectsController.State,
    menuOpen: Boolean,
    onMenuOpen: (Boolean) -> Unit,
    onBack: () -> Unit,
    onEnabled: (Boolean) -> Unit,
    onPreset: (String) -> Unit,
    onBand: (Int, Int) -> Unit,
    onPreamp: (Int) -> Unit,
) {
    val c = AuroraTheme.colors
    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(
                title = stringResource(R.string.equalizer),
                onBack = onBack,
                trailing = { AuroraSwitch(state.enabled, onEnabled) },
            )
            Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                Box {
                    GlassCard(Modifier.fillMaxWidth().height(56.dp), radius = 18.dp, onClick = { onMenuOpen(true) }) {
                        Row(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(state.preset, color = c.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.weight(1f))
                            androidx.compose.material3.Icon(Icons.Rounded.KeyboardArrowDown, null, tint = c.textPrimary)
                        }
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { onMenuOpen(false) }) {
                        (state.presets.ifEmpty { listOf("Custom", "Flat") }).forEach { preset ->
                            DropdownMenuItem(
                                text = { Text(preset) },
                                onClick = {
                                    onPreset(preset)
                                    onMenuOpen(false)
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (!state.attached) {
                    // Two different facts, worded differently. Nothing playing yet is not the
                    // same as a phone that will not run an equalizer, and the old copy blamed
                    // the device for the first one.
                    if (state.attempted) {
                        EmptyState(
                            stringResource(R.string.effects_not_available_title),
                            stringResource(R.string.effects_not_available_body),
                        )
                    } else {
                        EmptyState(
                            stringResource(R.string.effects_waiting_title),
                            stringResource(R.string.effects_waiting_body),
                        )
                    }
                } else {
                    GlassCard(Modifier.fillMaxWidth().weight(1f), radius = 26.dp) {
                        Row(
                            Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            state.bands.forEachIndexed { index, band ->
                                BandSlider(
                                    value = state.levels.getOrElse(index) { 0 },
                                    min = band.minLevel.toInt(),
                                    max = band.maxLevel.toInt(),
                                    enabled = state.enabled,
                                    onChange = { onBand(index, it) },
                                    label = if (band.centerHz >= 1000) "${band.centerHz / 1000}k" else "${band.centerHz}",
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.preamp), color = c.textPrimary, style = MaterialTheme.typography.titleMedium, modifier = Modifier.width(80.dp))
                    AuroraSlider(
                        value = state.preamp.toFloat(),
                        onValueChange = { onPreamp(it.toInt()) },
                        range = -12f..12f,
                        enabled = state.enabled,
                        modifier = Modifier.weight(1f),
                    )
                    Text((if (state.preamp > 0) "+" else "") + stringResource(R.string.preamp_db, state.preamp), color = c.textPrimary, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Pop", "Rock", "Jazz", "Dance").forEach { preset ->
                        PillButton(
                            text = preset,
                            selected = state.preset.equals(preset, true),
                            modifier = Modifier.weight(1f),
                            onClick = { onPreset(preset) },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                WaveField(
                    colors = listOf(Color(0xFF4FC3FF), Color(0xFF8C71FC), Color(0xFFFFA24D)),
                    lineCount = 14,
                    height = 90.dp,
                )
            }
        }
    }
}

@Composable
private fun BandSlider(
    value: Int,
    min: Int,
    max: Int,
    enabled: Boolean,
    onChange: (Int) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    val c = AuroraTheme.colors
    val span = (max - min).coerceAtLeast(1)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .width(44.dp)
                .weight(1f)
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectVerticalDragGestures { change, _ ->
                        val fraction = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                        onChange(min + (fraction * span).toInt())
                    }
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val trackW = 18f
                val cx = size.width / 2f
                drawLine(
                    color = c.sliderTrack,
                    start = Offset(cx, 0f),
                    end = Offset(cx, size.height),
                    strokeWidth = trackW,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                )
                val fraction = ((value - min).toFloat() / span).coerceIn(0f, 1f)
                val y = size.height * (1f - fraction)
                // The filled part glows, like the horizontal sliders.
                drawLine(
                    brush = Brush.verticalGradient(listOf(Color(0xFF5B8CFF), Color(0xFF8C71FC))),
                    start = Offset(cx, size.height),
                    end = Offset(cx, y),
                    strokeWidth = trackW * 2.4f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    alpha = 0.20f,
                )
                drawLine(
                    brush = Brush.verticalGradient(listOf(Color(0xFF5B8CFF), Color(0xFF8C71FC))),
                    start = Offset(cx, size.height),
                    end = Offset(cx, y),
                    strokeWidth = trackW,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                )
                // Large white thumb, as in the mockup.
                drawCircle(c.accent.copy(alpha = 0.25f), radius = 34f, center = Offset(cx, y))
                drawCircle(Color.White, radius = 22f, center = Offset(cx, y))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = c.textPrimary, style = MaterialTheme.typography.labelMedium)
    }
}
