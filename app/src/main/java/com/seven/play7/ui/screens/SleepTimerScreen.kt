package com.seven.play7.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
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
import com.seven.play7.ui.components.sleepClock
import com.seven.play7.ui.components.sleepLengthLabel
import com.seven.play7.ui.components.WaveField
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.playback.SleepTimerController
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
        onStart = { seconds -> vm.startSleepTimer(seconds) },
        onEndOfTrack = { vm.startSleepTimer(0, endOfTrack = true) },
        onCancel = { vm.cancelSleepTimer() },
    )
}

/** Stateless Sleep Timer body. */
@Composable
fun SleepTimerContent(
    state: SleepTimerState = SleepTimerState(),
    onBack: () -> Unit,
    onStart: (Long) -> Unit,
    onEndOfTrack: () -> Unit,
    onCancel: () -> Unit,
    // Frames can hand in a typed length; the app always starts with an empty field.
    initialCustomText: String = "",
) {
    val c = AuroraTheme.colors
    var selected by remember { mutableStateOf(30) }
    // Typed seconds, empty until he types. A field rather than a slider because he asked to
    // be able to set three seconds and prove the timer fires without waiting five minutes.
    var customText by remember { mutableStateOf(initialCustomText) }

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
                    val isSelected = customText.isBlank() && minutes == selected
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (isSelected) Brush.horizontalGradient(listOf(c.gradientStart, c.gradientEnd))
                                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            )
                            .clickable { customText = ""; selected = minutes },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            stringResource(R.string.minutes_short, minutes),
                            color = if (isSelected) Color.White else c.textPrimary,
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
                // Any length he likes, in seconds, down to three of them.
                Row(
                    Modifier.fillMaxWidth().height(56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.custom_timer),
                        color = if (customText.isNotBlank()) c.accent else c.textPrimary,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.size(12.dp))
                    Box(
                        Modifier.weight(1f).height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.cardFill)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f)) {
                                if (customText.isBlank()) {
                                    Text(
                                        stringResource(R.string.minimum_three_seconds),
                                        color = c.textSecondary,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                                BasicTextField(
                                    value = customText,
                                    // Digits only, five at most, so the field cannot hold
                                    // something the timer would refuse.
                                    onValueChange = { typed ->
                                        customText = typed.filter { it.isDigit() }.take(5)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = MaterialTheme.typography.titleMedium.copy(color = c.textPrimary),
                                    cursorBrush = SolidColor(c.accent),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Text(
                                stringResource(R.string.seconds_unit),
                                color = c.textSecondary,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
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
                                sleepLengthLabel(state.totalMs),
                                sleepClock(state.remainingMs),
                            )
                        },
                        color = c.textPrimary,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(8.dp))
                    PillButton(stringResource(R.string.cancel_timer), selected = false, onClick = onCancel)
                } else {
                    // The button says what it is about to start, so the screen states its own
                    // condition: whichever way the length was set, he can read it back before
                    // he taps, and the label follows the preset the moment he picks another.
                    val chosenSeconds = customText.toLongOrNull()
                        ?.coerceIn(SleepTimerController.MIN_SECONDS, SleepTimerController.MAX_SECONDS)
                        ?: (selected * 60L)
                    GradientButton(
                        text = stringResource(R.string.start_timer_for, sleepLengthLabel(chosenSeconds * 1_000L)),
                        height = 56.dp,
                        onClick = { onStart(chosenSeconds) },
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

