package com.seven.play7.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.theme.LocalRoundedCorners

@Composable
fun GradientButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    height: Dp = 56.dp,
    enabled: Boolean = true,
    start: Color? = null,
    end: Color? = null,
    onClick: () -> Unit,
) {
    val c = AuroraTheme.colors
    val rounded = LocalRoundedCorners.current
    val shape = RoundedCornerShape(if (rounded) 20.dp else 8.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(height)
            .shadow(16.dp, shape, ambientColor = c.gradientStart.copy(alpha = 0.45f), spotColor = c.gradientStart.copy(alpha = 0.45f))
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(start ?: c.gradientStart, end ?: c.gradientEnd)))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
            Box(Modifier.size(10.dp))
        }
        Text(text, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun PillButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selected: Boolean = false,
    height: Dp = 44.dp,
    onClick: () -> Unit,
) {
    val c = AuroraTheme.colors
    val shape = CircleShape
    val bg = if (selected) {
        Brush.horizontalGradient(listOf(c.gradientStart, c.gradientEnd))
    } else {
        Brush.horizontalGradient(listOf(c.cardFill, c.cardFill))
    }
    Row(
        modifier
            .height(height)
            .clip(shape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = if (selected) Color.White else c.textPrimary, modifier = Modifier.size(18.dp))
            Box(Modifier.size(8.dp))
        }
        Text(
            text,
            color = if (selected) Color.White else c.textPrimary,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
fun IconCircle(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    tint: Color? = null,
    background: Color? = null,
    onClick: (() -> Unit)? = null,
    mirrorInRtl: Boolean = false,
    contentDescription: String? = null,
) {
    val c = AuroraTheme.colors
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(background ?: Color.Transparent)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current ==
            androidx.compose.ui.unit.LayoutDirection.Rtl
        Icon(
            icon, contentDescription,
            tint = tint ?: c.textPrimary,
            modifier = Modifier.size(size * 0.55f)
                .then(if (mirrorInRtl && rtl) Modifier.scale(-1f, 1f) else Modifier),
        )
    }
}
