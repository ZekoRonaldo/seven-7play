package com.seven.play7.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seven.play7.R
import com.seven.play7.ui.components.WaveLandscape
import com.seven.play7.ui.components.WaveStyle
import com.seven.play7.ui.theme.AuroraTheme
import androidx.compose.ui.res.stringResource

/**
 * The visualiser styles, each shown as the thing itself rather than described: a live strip
 * of that style at the same band levels, so the choice is a picture.
 *
 * The first one, Aurora, is what the mockups draw and is marked as the default.
 */
@Composable
fun WaveStyleSheet(
    selected: Int,
    levels: FloatArray?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = AuroraTheme.colors
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(c.playerTop, c.playerBottom)))
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(4.dp).padding(horizontal = 120.dp).background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(2.dp)))
        Text(
            stringResource(R.string.visualiser_style),
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        WaveStyle.entries.forEachIndexed { index, style ->
            val isSelected = index == selected
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isSelected) Color.White.copy(alpha = 0.10f) else Color.Transparent)
                    .border(
                        1.dp,
                        if (isSelected) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.10f),
                        RoundedCornerShape(18.dp),
                    )
                    .clickable { onSelect(index) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(width = 96.dp, height = 56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.verticalGradient(listOf(c.playerTop, c.playerBottom))),
                ) {
                    WaveLandscape(
                        colors = listOf(Color(0xFF3FB6FF), Color(0xFF8C71FC), Color(0xFFFF7BD1), Color(0xFFFF8A4C)),
                        height = 56.dp,
                        levels = levels,
                        style = style,
                        stars = false,
                    )
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(style.labelRes), color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        if (index == 0) {
                            Box(Modifier.padding(start = 8.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF5838FD)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                                Text(stringResource(R.string.default_label), color = Color.White, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Box(Modifier.weight(1f))
                        Text(
                            if (isSelected) stringResource(R.string.selected) else stringResource(R.string.use),
                            color = if (isSelected) Color(0xFF9B8BFF) else Color.White.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        stringResource(styleDescription(style)),
                        color = Color.White.copy(alpha = 0.65f),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
        Box(Modifier.height(8.dp))
    }
}

private fun styleDescription(style: WaveStyle): Int = when (style) {
    WaveStyle.AURORA -> R.string.wave_style_aurora_desc
    WaveStyle.PEAKS -> R.string.wave_style_peaks_desc
    WaveStyle.BARS -> R.string.wave_style_bars_desc
}
