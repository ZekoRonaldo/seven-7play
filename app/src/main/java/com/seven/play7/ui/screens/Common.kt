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
import androidx.compose.ui.Modifier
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

@Composable
fun QuickTile(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = AuroraTheme.colors
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        GlassCard(modifier = Modifier.size(64.dp), radius = 20.dp, onClick = onClick) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = c.accent, modifier = Modifier.size(28.dp))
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
