package com.seven.play7.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.theme.Tokens
import com.seven.play7.R

@Composable
fun AuroraSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = AuroraTheme.colors
    val track by animateColorAsState(
        if (checked) c.accent else c.textPrimary.copy(alpha = 0.18f),
        label = stringResource(R.string.track),
    )
    val offset by animateDpAsState(if (checked) 24.dp else 2.dp, label = stringResource(R.string.thumb))
    Box(
        modifier
            .size(width = 52.dp, height = 30.dp)
            .clip(CircleShape)
            .background(
                if (checked) Brush.horizontalGradient(listOf(c.accent, c.gradientEnd)) else Brush.horizontalGradient(listOf(track, track))
            )
            .then(if (enabled) Modifier.clickable { onCheckedChange(!checked) } else Modifier)
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .offset(x = offset)
                .size(26.dp)
                .shadow(6.dp, CircleShape, ambientColor = Color.White, spotColor = Color.White)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun OnBadge(text: String = "ON", modifier: Modifier = Modifier) {
    val c = AuroraTheme.colors
    Box(
        modifier
            .clip(CircleShape)
            .background(Brush.horizontalGradient(listOf(Tokens.SelectedChip, c.accent)))
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        androidx.compose.material3.Text(
            text,
            color = Color.White,
            style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
        )
    }
}
