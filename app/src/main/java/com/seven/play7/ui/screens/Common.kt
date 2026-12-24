package com.seven.play7.ui.screens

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
import androidx.compose.ui.draw.scale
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

@Composable
fun QuickTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    area: com.seven.play7.ui.theme.IconArea = com.seven.play7.ui.theme.IconArea.LIBRARY,
    index: Int = 0,
    total: Int = 4,
) {
    val c = AuroraTheme.colors
    val paint = com.seven.play7.ui.theme.iconPaint(area, index, total)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        GlassCard(modifier = Modifier.size(64.dp), radius = 20.dp, onClick = onClick) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = paint.tint, modifier = Modifier.size(28.dp))
            }
        }
        Box(Modifier.size(6.dp))
        // One line inside the tile's own width: with a large system font these
        // labels used to run into each other.
        Text(
            label,
            color = c.textPrimary,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            // The gap matters at a large system font, where the label fills its tile.
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
        )
    }
}

@Composable
fun EmptyState(title: String, subtitle: String, action: String? = null, onAction: (() -> Unit)? = null) {
    val c = AuroraTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        GlassCard(Modifier.size(84.dp), radius = 28.dp) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.GraphicEq, null, tint = c.accent, modifier = Modifier.size(36.dp))
            }
        }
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
