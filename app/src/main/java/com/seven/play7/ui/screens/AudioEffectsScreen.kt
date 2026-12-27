package com.seven.play7.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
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
import com.seven.play7.ui.components.OnBadge
import com.seven.play7.ui.components.SectionHeader
import com.seven.play7.ui.components.WaveField
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.viewmodel.EffectsViewModel
import com.seven.play7.R

@Composable
fun AudioEffectsScreen(nav: NavHostController) {
    val vm: EffectsViewModel = hiltViewModel()
    val state by vm.effects.state.collectAsStateWithLifecycle()

    AudioEffectsContent(
        state = state,
        onBack = { nav.popBackStack() },
        onEnabled = { vm.effects.setEnabled(it) },
        onBass = { vm.effects.setBass(it) },
        onVirtualizer = { vm.effects.setVirtualizer(it) },
        onLoudness = { vm.effects.setLoudness(it) },
        onBalance = { vm.effects.setBalance(it) },
    )
}

@Composable
fun AudioEffectsContent(
    state: com.seven.play7.playback.EffectsController.State,
    onBack: () -> Unit,
    onEnabled: (Boolean) -> Unit,
    onBass: (Int) -> Unit,
    onVirtualizer: (Boolean) -> Unit,
    onLoudness: (Boolean) -> Unit,
    onBalance: (Float) -> Unit,
) {
    val c = AuroraTheme.colors
    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(
                title = stringResource(R.string.audio_effects),
                onBack = onBack,
                trailing = { AuroraSwitch(state.enabled, onEnabled) },
            )
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                Text(stringResource(R.string.preset_label, state.preset), color = c.textSecondary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                // 3D Surround card: flat gradient card, no 3D artwork
                GlassCard(Modifier.fillMaxWidth().height(150.dp), radius = 24.dp) {
                    Box(Modifier.fillMaxSize().background(
                        Brush.linearGradient(listOf(Color(0xFF2A1E5C), Color(0xFF4B3AA8), Color(0xFF6B4BFF)))
                    )) {
                        Column(Modifier.fillMaxSize().padding(18.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.s_3d_surround), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.weight(1f))
                                OnBadge(stringResource(if (state.virtualizerOn) R.string.on else R.string.off))
                            }
                            Spacer(Modifier.weight(1f))
                            Text(
                                // Before a session exists there is nothing to report about the
                                // device, so it says that instead of claiming it cannot.
                                stringResource(
                                    when {
                                        !state.attempted -> R.string.effects_waiting_short
                                        state.virtualizerSupported -> R.string.virtualizer_supported
                                        else -> R.string.not_supported_on_device
                                    }
                                ),
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                GlassCard(Modifier.fillMaxWidth(), radius = 22.dp) {
                    Column(Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.bass_boost), color = c.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.weight(1f))
                            Text(stringResource(R.string.bass_boost_db, state.bassBoost / 100), color = c.textPrimary, style = MaterialTheme.typography.bodyMedium)
                        }
                        AuroraSlider(
                            value = state.bassBoost.toFloat(),
                            onValueChange = { onBass(it.toInt()) },
                            range = 0f..1000f,
                            enabled = state.bassSupported,
                        )
                        if (!state.bassSupported) {
                            Text(
                                stringResource(
                                    if (state.attempted) {
                                        R.string.bass_boost_is_not_supported_on_this_devi
                                    } else {
                                        R.string.effects_waiting_short
                                    }
                                ),
                                color = c.textSecondary,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                GlassCard(Modifier.fillMaxWidth(), radius = 22.dp) {
                    Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.virtualizer), color = c.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.weight(1f))
                        AuroraSwitch(state.virtualizerOn, onVirtualizer, enabled = state.virtualizerSupported)
                    }
                }
                Spacer(Modifier.height(10.dp))
                GlassCard(Modifier.fillMaxWidth(), radius = 22.dp) {
                    Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.loudness_enhancer), color = c.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.weight(1f))
                        AuroraSwitch(state.loudnessOn, onLoudness, enabled = state.loudnessSupported)
                    }
                }
                Spacer(Modifier.height(14.dp))
                SectionHeader(stringResource(R.string.volume_balance))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.l), color = c.textPrimary, style = MaterialTheme.typography.titleMedium)
                    AuroraSlider(
                        value = state.balance,
                        onValueChange = onBalance,
                        range = -1f..1f,
                        modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                    )
                    Text(stringResource(R.string.r), color = c.textPrimary, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(10.dp))
                WaveField(
                    colors = listOf(Color(0xFF6A5BFF), Color(0xFF9B7BFF), Color(0xFFC08BFF)),
                    lineCount = 16,
                    height = 120.dp,
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
