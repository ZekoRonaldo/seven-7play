package com.seven.play7.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seven.play7.R
import com.seven.play7.ui.components.PillButton

/**
 * What Playback opens: the speed he already had, and the crossfade.
 *
 * The crossfade is a row of choices rather than a slider, because the length is a deliberate
 * choice and a slider invites fiddling. Zero is named "Off" and does nothing at all, which is
 * the promise: with it off the player is exactly the gapless player it is today.
 */
@Composable
fun PlaybackSheet(
    speed: Float,
    crossfadeSeconds: Int,
    onSpeed: (Float) -> Unit,
    onCrossfade: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.playback_speed),
            color = Color.White.copy(alpha = 0.75f),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Column(Modifier.padding(top = 6.dp)) {
            listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).forEach { option ->
                PillButton(
                    text = "${option}x",
                    selected = speed == option,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    onClick = { onSpeed(option) },
                )
            }
        }

        Column(Modifier.padding(top = 14.dp)) {
            Text(
                stringResource(R.string.crossfade),
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(R.string.crossfade_hint),
                color = Color.White.copy(alpha = 0.55f),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 2.dp),
            )
            Column(Modifier.padding(top = 6.dp)) {
                listOf(0, 2, 4, 6, 8, 10, 12).forEach { seconds ->
                    PillButton(
                        text = if (seconds == 0) {
                            stringResource(R.string.off)
                        } else {
                            stringResource(R.string.crossfade_seconds, seconds)
                        },
                        selected = crossfadeSeconds == seconds,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        onClick = { onCrossfade(seconds) },
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth().height(4.dp), horizontalArrangement = Arrangement.Center) {}
    }
}
