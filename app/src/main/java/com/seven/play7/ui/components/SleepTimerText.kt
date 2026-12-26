package com.seven.play7.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.seven.play7.R
import com.seven.play7.playback.SleepTimerController
import com.seven.play7.ui.theme.AuroraTheme

/**
 * The sleep timer's controls, in one place.
 *
 * Two surfaces set the timer: the Sleep Timer screen and the quick sheet behind the moon button
 * on the playing screen. They lay the presets out differently, because one is a full screen and
 * the other is a sheet, but the parts that decide anything are here: the length the Start button
 * will start, the words it uses, and the typed-seconds field. Neither surface can drift from the
 * other, and both are driven by the same controller.
 */

/** mm:ss left, or h:mm past the hour, for the countdown itself. */
fun sleepClock(ms: Long): String {
    val totalSeconds = (ms + 999) / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return if (minutes >= 60) {
        "${minutes / 60}h${(minutes % 60).toString().padStart(2, '0')}"
    } else {
        "$minutes:${seconds.toString().padStart(2, '0')}"
    }
}

/**
 * How long the timer was set for: "45 s" under a minute, "30 min" on a whole minute, and
 * "1:30" for anything in between, which is what a typed length usually is.
 */
@Composable
fun sleepLengthLabel(totalMs: Long): String {
    val seconds = totalMs / 1000
    return when {
        seconds < 60 -> stringResource(R.string.seconds_short, seconds.toInt())
        seconds % 60 == 0L -> stringResource(R.string.minutes_short, (seconds / 60).toInt())
        else -> sleepClock(totalMs)
    }
}

/**
 * The length a Start button will start: the typed seconds when the field has something in it,
 * clamped to what the timer allows, otherwise the chosen preset. Clamping here means the label
 * and the action can never promise a length the timer would refuse.
 */
fun sleepChosenSeconds(customText: String, selectedMinutes: Int): Long =
    customText.trim().toLongOrNull()
        ?.coerceIn(SleepTimerController.MIN_SECONDS, SleepTimerController.MAX_SECONDS)
        ?: (selectedMinutes * 60L)

/** "Start 30 min timer", so the button states what it is about to do. */
@Composable
fun sleepStartLabel(seconds: Long): String =
    stringResource(R.string.start_timer_for, sleepLengthLabel(seconds * 1_000L))

/**
 * The Custom row: a label, a digits-only field for seconds, and the unit. The floor is written
 * into the field as its placeholder so nobody has to guess what the smallest length is.
 */
@Composable
fun SleepTimerCustomRow(
    text: String,
    onText: (String) -> Unit,
    modifier: Modifier = Modifier,
    fieldHeight: Dp = 48.dp,
    // The quick sheet sits on the player's dark gradient, the Sleep Timer screen on the light
    // one, so the row takes its ink from whichever surface it is on.
    onDark: Boolean = false,
) {
    val c = AuroraTheme.colors
    val labelColor = when {
        text.isNotBlank() -> c.accent
        onDark -> Color.White
        else -> c.textPrimary
    }
    val inkColor = if (onDark) Color.White else c.textPrimary
    val quietColor = if (onDark) Color.White.copy(alpha = 0.55f) else c.textSecondary
    val fillColor = if (onDark) Color.White.copy(alpha = 0.10f) else c.cardFill
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.custom_timer),
            color = labelColor,
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.width(12.dp))
        Box(
            Modifier.weight(1f).height(fieldHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(fillColor)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    if (text.isBlank()) {
                        Text(
                            stringResource(R.string.minimum_three_seconds),
                            color = quietColor,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    BasicTextField(
                        value = text,
                        // Digits only, five at most, so the field cannot hold something the
                        // timer would refuse.
                        onValueChange = { typed -> onText(typed.filter { it.isDigit() }.take(5)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = MaterialTheme.typography.titleMedium.copy(color = inkColor),
                        cursorBrush = SolidColor(c.accent),
                        modifier = Modifier.fillMaxWidth().testTag("sleep_custom_field"),
                    )
                }
                Text(
                    stringResource(R.string.seconds_unit),
                    color = quietColor,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
