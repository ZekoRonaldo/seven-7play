package com.seven.play7.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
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
    icon: com.seven.play7.ui.theme.SevenIcon,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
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
        com.seven.play7.ui.theme.SevenIconTile(icon = icon, size = 38.dp)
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
                // Two lines, so a 1.5x system font wraps the hint instead of
                // cutting it to "Theme, scanni...".
                Text(
                    subtitle,
                    color = c.textSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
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
        // A section title is a real label at any font scale: it steps its size down
        // to stay whole ("Recently Played" was "Recently Play..." at 320dp/1.5x).
        com.seven.play7.ui.screens.FittedText(
            text = text,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = c.textPrimary,
            // The end padding keeps the title clear of "See All" when the title
            // takes the whole line at a large font.
            modifier = Modifier.weight(1f).padding(end = 12.dp),
            minSizeSp = 12f,
            align = androidx.compose.ui.text.style.TextAlign.Start,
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
    val showArt = com.seven.play7.ui.theme.LocalShowAlbumArt.current
    val shape = RoundedCornerShape(if (rounded) radius else 4.dp)
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(c.accent.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center,
    ) {
        // The note sits under the image at every size: an empty or failed load shows the note
        // ("no picture"), never a bare square ("broken picture"). His library has no cover art
        // at all, so this is the permanent state of every row on his phone.
        Icon(
            Icons.Outlined.MusicNote,
            null,
            tint = c.textPrimary.copy(alpha = 0.5f),
            modifier = Modifier.size(size * 0.45f),
        )
        if (model != null && showArt) {
            AsyncImage(
                model = model,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size).clip(shape),
            )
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
    // The Home crop puts the artist on the bold top line with the title under it; the
    // Queue crop does the opposite, and the type tokens ("row title 17 sp Medium,
    // secondary 14 sp") back the title-first form. Each list follows its own crop.
    artistFirst: Boolean = false,
    // Home's rows sit in their own soft container, as its crop shows. Rows elsewhere
    // sit on their panel, so this is opt-in. No blur on a list row, ever.
    container: Boolean = false,
    // Multi-select: a long press starts it, and a chosen row wears the accent plus a tick,
    // so the selection does not rest on colour alone.
    selected: Boolean = false,
    onLongClick: (() -> Unit)? = null,
) {
    val c = AuroraTheme.colors
    val rowShape = RoundedCornerShape(20.dp)
    // A row with no artist tag keeps its title on the bold line: never a bold
    // "Unknown artist" repeated down the whole list.
    val hasArtist = artist.isNotBlank() && !artist.equals("Unknown artist", ignoreCase = true)
    val topLine = if (artistFirst && hasArtist) artist else title
    val secondLine: String? = when {
        !artistFirst -> artist
        hasArtist -> title
        else -> null
    }
    Row(
        modifier
            .fillMaxWidth()
            .clip(rowShape)
            .then(
                if (container) {
                    Modifier.background(c.cardFill).border(1.dp, c.glassBorder, rowShape)
                } else Modifier
            )
            .then(
                if (selected) {
                    Modifier.background(c.accent.copy(alpha = 0.16f)).border(1.dp, c.accent, rowShape)
                } else Modifier
            )
            .then(
                when {
                    onLongClick != null ->
                        Modifier.combinedClickable(onClick = onClick ?: {}, onLongClick = onLongClick)
                    onClick != null -> Modifier.clickable(onClick = onClick)
                    else -> Modifier
                }
            )
            .padding(vertical = 7.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Box(Modifier.width(8.dp))
        }
        Artwork(artwork, size = 52.dp)
        Box(Modifier.width(12.dp))
        // Clipped: a title that ends in a neutral character after Arabic (a pipe, a dash,
        // an ampersand) can lay that glyph out past the edge of its box, and it used to
        // reach the duration. Clipping the column makes the gap unbreakable whatever the
        // title ends with, at any font scale and in either direction.
        Column(
            Modifier.weight(1f).clipToBounds(),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                topLine,
                color = c.textPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            // The second line is the whole name at any font scale: at 320dp with a 1.5x
            // system font it used to end in an ellipsis ("Imagine Drago...").
            if (secondLine != null) {
                com.seven.play7.ui.screens.FittedText(
                    text = secondLine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSecondary,
                    modifier = Modifier.fillMaxWidth(),
                    minSizeSp = 10f,
                    align = androidx.compose.ui.text.style.TextAlign.Start,
                )
            }
        }
        if (trailingText != null) {
            // The time keeps its own column: a gap the title cannot cross, and a
            // fixed width so times line up down the list. A title that ends in
            // Arabic used to reach the column edge and touch the time, because a
            // bidi line ends flush with no trailing space to separate them.
            Box(Modifier.width(12.dp))
            Text(
                trailingText,
                color = c.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                modifier = Modifier.widthIn(min = 44.dp),
            )
        }
        if (selected) {
            Box(Modifier.width(6.dp))
            Icon(
                androidx.compose.material.icons.Icons.Rounded.Check,
                contentDescription = null,
                tint = c.accent,
                modifier = Modifier.size(20.dp),
            )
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
