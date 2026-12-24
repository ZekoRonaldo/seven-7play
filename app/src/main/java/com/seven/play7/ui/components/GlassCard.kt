package com.seven.play7.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.theme.LocalRoundedCorners

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Dp = 20.dp,
    fill: Color? = null,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = AuroraTheme.colors
    val rounded = LocalRoundedCorners.current
    val shape = RoundedCornerShape(if (rounded) radius else 6.dp)
    var m = modifier
        .shadow(14.dp, shape, ambientColor = c.accent.copy(alpha = 0.30f), spotColor = c.accent.copy(alpha = 0.30f))
        .clip(shape)
        .background(fill ?: c.glassFill)
        .border(1.dp, borderColor ?: c.glassBorder, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Box(m, content = content)
}

/** Card with a gradient sheen, used for the "Your Music" banner and the mini player. */
@Composable
fun GradientCard(
    modifier: Modifier = Modifier,
    start: Color,
    end: Color,
    radius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val rounded = LocalRoundedCorners.current
    val shape = RoundedCornerShape(if (rounded) radius else 6.dp)
    var m = modifier
        .shadow(18.dp, shape, ambientColor = start.copy(alpha = 0.5f), spotColor = start.copy(alpha = 0.5f))
        .clip(shape)
        .background(Brush.linearGradient(listOf(start, end)))
    if (onClick != null) m = m.clickable(onClick = onClick)
    Box(m, content = content)
}
