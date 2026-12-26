package com.seven.play7.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.components.GlassCard
import com.seven.play7.ui.components.GradientButton
import com.seven.play7.ui.components.PillButton
import com.seven.play7.ui.components.WaveField
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.playback.SleepTimerMode
import com.seven.play7.playback.SleepTimerState
import com.seven.play7.ui.viewmodel.PlayerViewModel
import com.seven.play7.R

@Composable
fun SleepTimerScreen(nav: NavHostController) {
    val c = AuroraTheme.colors
    val vm: PlayerViewModel = hiltViewModel()
    val sleep by vm.sleep.collectAsStateWithLifecycle()
    SleepTimerContent(
        state = sleep,
        onBack = { nav.popBackStack() },
        onStart = { minutes -> vm.startSleepTimer(minutes) },
        onEndOfTrack = { vm.startSleepTimer(0, endOfTrack = true) },
        onCancel = { vm.cancelSleepTimer() },
    )
}

/** Stateless Sleep Timer body. */
@Composable
fun SleepTimerContent(
    state: SleepTimerState = SleepTimerState(),
    onBack: () -> Unit,
    onStart: (Int) -> Unit,
    onEndOfTrack: () -> Unit,
    onCancel: () -> Unit,
) {
    val c = AuroraTheme.colors
    var selected by remember { mutableStateOf(30) }
    var custom by remember { mutableStateOf(false) }
    var customMinutes by remember { mutableStateOf(20f) }

    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(title = stringResource(R.string.sleep_timer), onBack = onBack)
            Column(Modifier.fillMaxSize().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(10.dp))
                GlassCard(Modifier.size(150.dp), radius = 75.dp) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Bedtime, null, tint = c.accent, modifier = Modifier.size(64.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.stop_playback_in), color = c.textPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                listOf(15, 30, 45, 60, 90).forEach { minutes ->
                    val isSelected = !custom && minutes == selected
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (isSelected) Brush.horizontalGradient(listOf(c.gradientStart, c.gradientEnd))
                                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            )
                            .clickable { custom = false; selected = minutes },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            stringResource(R.string.minutes_short, minutes),
                            color = if (isSelected) Color.White else c.textPrimary,
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
                // A custom time, not just the five presets.
                Row(
                    Modifier.fillMaxWidth().height(52.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (custom) {
                            stringResource(R.string.minutes_short, customMinutes.toInt())
                        } else {
                            stringResource(R.string.custom_timer)
                        },
                        color = if (custom) c.accent else c.textPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.clickable { custom = true },
                    )
                    com.seven.play7.ui.components.AuroraSlider(
                        value = customMinutes,
                        onValueChange = { customMinutes = it; custom = true },
                        range = 5f..180f,
                        modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                PillButton(stringResource(R.string.end_of_current_track), selected = false, onClick = onEndOfTrack)
                Spacer(Modifier.weight(1f))
                if (state.mode != SleepTimerMode.OFF) {
                    Text(
                        when (state.mode) {
                            SleepTimerMode.END_OF_TRACK -> stringResource(R.string.end_of_track)
                            else -> stringResource(
                                R.string.timer_label_remaining,
                                stringResource(R.string.minutes_short, state.minutes),
                                format(state.remainingMs),
                            )
                        },
                        color = c.textPrimary,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(8.dp))
                    PillButton(stringResource(R.string.cancel_timer), selected = false, onClick = onCancel)
                } else {
                    GradientButton(
                        text = stringResource(R.string.start),
                        height = 56.dp,
                        onClick = { onStart(if (custom) customMinutes.toInt() else selected) },
                    )
                }
                Spacer(Modifier.height(16.dp))
                WaveField(
                    colors = listOf(c.accent, Color(0xFFFF9AC4), Color(0xFFFFC27A)),
                    lineCount = 14,
                    height = 110.dp,
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

private fun format(ms: Long): String {
    val total = ms / 1000
    return "%d:%02d".format(total / 60, total % 60)
}
