package com.seven.play7.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.seven.play7.nav.Routes
import com.seven.play7.nav.toTab
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraBottomNav
import com.seven.play7.ui.components.GlassCard
import com.seven.play7.ui.components.NavTab
import com.seven.play7.ui.theme.AuroraTheme

/** Background + optional bottom nav + mini player, shared by every main screen. */
@Composable
fun AuroraScaffold(
    nav: NavHostController,
    selectedTab: NavTab?,
    miniPlayer: @Composable (() -> Unit)? = null,
    content: @Composable (androidx.compose.foundation.layout.ColumnScope.() -> Unit),
) {
    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).fillMaxWidth()) { content() }
            miniPlayer?.invoke()
            if (selectedTab != null) {
                AuroraBottomNav(
                    selected = selectedTab,
                    onSelect = { tab ->
                        when (tab) {
                            NavTab.HOME -> nav.toTab(Routes.HOME)
                            NavTab.SEARCH -> nav.toTab(Routes.SEARCH)
                            NavTab.LIBRARY -> nav.toTab(Routes.LIBRARY)
                            NavTab.MORE -> nav.toTab(Routes.MORE)
                        }
                    },
                )
            }
        }
    }
}

/** A "go forward" chevron. Mirrors itself in RTL, where forward is leftwards. */
@Composable
fun ForwardChevron(
    tint: androidx.compose.ui.graphics.Color,
    size: androidx.compose.ui.unit.Dp = 22.dp,
    modifier: Modifier = Modifier,
) {
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current ==
        androidx.compose.ui.unit.LayoutDirection.Rtl
    Icon(
        Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = tint,
        modifier = modifier.size(size).then(if (rtl) Modifier.scale(-1f, 1f) else Modifier),
    )
}

/** The smallest the Quick Access label may shrink to and still be readable. */
private const val MinQuickLabelSp = 8f

@Composable
fun QuickTile(
    icon: com.seven.play7.ui.theme.SevenIcon,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
) {
    val c = AuroraTheme.colors
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        // The crop's tile is a pale frosted square with a coloured outline glyph, not a
        // solid gradient block. Tokens: glass card fill, 1 dp white 60% border.
        val shape = RoundedCornerShape(20.dp)
        // His tiles are near-white frosted cards with a soft shadow under them, so they sit
        // on the sky instead of tinting it. Flat translucent lavender read as a tint.
        Box(
            Modifier
                .size(64.dp)
                .shadow(elevation = 8.dp, shape = shape, clip = false)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFBFAFF).copy(alpha = 0.96f), Color(0xFFE9E6FB).copy(alpha = 0.88f))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.75f), shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            // His glyph fills about half the tile, and it is lit rather than flat: the
            // person runs light at the head into a darker body, the disc has a bright ring.
            // The glyph is drawn white and then filled with a vertical gradient through its
            // own shape (SrcIn), which gives that depth without a bevel or a shine.
            val base = tint ?: icon.top
            Box(
                Modifier
                    .size(38.dp)
                    // The blend has to happen inside its own layer, or SrcIn paints the
                    // whole square instead of only the glyph's pixels.
                    .graphicsLayer {
                        compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(
                                androidx.compose.ui.graphics.lerp(base, Color.White, 0.38f),
                                base,
                                androidx.compose.ui.graphics.lerp(base, Color.Black, 0.22f),
                            )
                        ),
                        blendMode = androidx.compose.ui.graphics.BlendMode.SrcIn,
                    )
                }
            ) {
                Icon(
                    imageVector = icon.glyph,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
        Box(Modifier.size(6.dp))
        // The label is the real word at every width and font scale. It used to be
        // one line with an ellipsis, so at 320dp with a large system font it read
        // "Arti..." and "Alb...". The size steps down until the whole word fits,
        // and the padding keeps neighbouring labels from touching each other.
        FittedText(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = c.textPrimary,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
            minSizeSp = MinQuickLabelSp,
        )
    }
}

/**
 * One line of text that steps its size down until the whole word fits its width,
 * instead of ending in an ellipsis. Used where a label has to stay readable at a
 * large system font on a narrow phone: the Quick Access tiles and the tab bar.
 */
@Composable
fun FittedText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    minSizeSp: Float = 8f,
    align: androidx.compose.ui.text.style.TextAlign = androidx.compose.ui.text.style.TextAlign.Center,
) {
    BoxWithConstraints(modifier) {
        val available = constraints.maxWidth.toFloat()
        val measurer = androidx.compose.ui.text.rememberTextMeasurer()
        val fitted = remember(text, available, style, minSizeSp, measurer) {
            var size = style.fontSize.value
            var candidate = style.copy(fontSize = size.sp)
            while (size > minSizeSp) {
                val width = measurer.measure(
                    text = androidx.compose.ui.text.AnnotatedString(text),
                    style = candidate,
                    maxLines = 1,
                    softWrap = false,
                ).size.width
                if (width <= available) break
                size -= 0.5f
                candidate = style.copy(fontSize = size.sp)
            }
            candidate
        }
        Text(
            text = text,
            color = color,
            style = fitted,
            maxLines = 1,
            softWrap = false,
            // Even at the smallest size a very long title can still be wider than the
            // space it has. It ends in an ellipsis rather than being cut mid-letter.
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            textAlign = align,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun EmptyState(
    title: String,
    subtitle: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    icon: com.seven.play7.ui.theme.SevenIcon = com.seven.play7.ui.theme.SevenIcons.Library,
) {
    val c = AuroraTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // The same colourised tile as every other icon in the app.
        com.seven.play7.ui.theme.SevenIconTile(icon = icon, size = 72.dp)
        Box(Modifier.size(18.dp))
        Text(title, color = c.textPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Box(Modifier.size(6.dp))
        Text(subtitle, color = c.textSecondary, style = MaterialTheme.typography.bodyMedium)
        if (action != null && onAction != null) {
            Box(Modifier.size(18.dp))
            com.seven.play7.ui.components.PillButton(text = action, selected = true, onClick = onAction)
        }
    }
}
