package com.seven.play7.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.theme.LocalRoundedCorners

/** Settings-style row: icon tile, title, subtitle, chevron. */
@Composable
fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    area: com.seven.play7.ui.theme.IconArea = com.seven.play7.ui.theme.IconArea.APP,
    index: Int = 0,
    total: Int = 1,
    primary: Boolean = false,
) {
    val paint = com.seven.play7.ui.theme.iconPaint(area, index, total, primary)
    val c = AuroraTheme.colors
    val rounded = LocalRoundedCorners.current
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (rounded) 20.dp else 6.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(if (rounded) 12.dp else 4.dp))
                .background(paint.tile),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = tint ?: paint.tint, modifier = Modifier.size(21.dp))
        }
        Box(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = c.textPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    color = c.textSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            trailing()
        } else if (onClick != null) {
            com.seven.play7.ui.screens.ForwardChevron(tint = c.textTertiary, size = 22.dp)
        }
    }
}

@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val c = AuroraTheme.colors
    Row(
        modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text,
            color = c.textPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (action != null && onAction != null) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(onClick = onAction)) {
                Text(action, color = c.textPrimary, style = MaterialTheme.typography.bodyMedium)
                com.seven.play7.ui.screens.ForwardChevron(tint = c.textPrimary, size = 18.dp)
            }
        }
    }
}

/** Artwork tile with rounded corners and a soft fallback. */
@Composable
fun Artwork(
    model: Any?,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    radius: Dp = 12.dp,
) {
    val c = AuroraTheme.colors
    val rounded = LocalRoundedCorners.current
    val shape = RoundedCornerShape(if (rounded) radius else 4.dp)
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(c.accent.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center,
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size).clip(shape),
            )
        } else {
            Icon(Icons.Rounded.MusicNote, null, tint = c.textPrimary.copy(alpha = 0.5f), modifier = Modifier.size(size * 0.45f))
        }
    }
}

@Composable
fun SongRow(
    title: String,
    artist: String,
    artwork: Any?,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    leading: @Composable (() -> Unit)? = null,
) {
    val c = AuroraTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 7.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Box(Modifier.width(8.dp))
        }
        Artwork(artwork, size = 52.dp)
        Box(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                title,
                color = c.textPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                artist,
                color = c.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailingText != null) {
            Text(trailingText, color = c.textSecondary, style = MaterialTheme.typography.bodyMedium)
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun ListCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    GlassCard(modifier.fillMaxWidth(), radius = 22.dp) {
        Column(Modifier.padding(vertical = 6.dp)) { content() }
    }
}

@Composable
fun DividerLine(modifier: Modifier = Modifier) {
    val c = AuroraTheme.colors
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .padding(horizontal = 16.dp)
            .background(c.textPrimary.copy(alpha = 0.06f))
    )
}
