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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.seven.play7.ui.theme.AuroraTheme

enum class NavTab(val label: String, val filled: ImageVector, val outlined: ImageVector) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    SEARCH("Search", Icons.Filled.Search, Icons.Outlined.Search),
    LIBRARY("Library", Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic),
    MORE("More", Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz),
}

@Composable
fun AuroraBottomNav(
    selected: NavTab,
    onSelect: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = AuroraTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(c.navBarFill)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavTab.entries.forEachIndexed { position, tab ->
            val active = tab == selected
            val area = when (tab) {
                NavTab.HOME -> com.seven.play7.ui.theme.IconArea.PLAYBACK
                NavTab.SEARCH -> com.seven.play7.ui.theme.IconArea.LIBRARY
                NavTab.LIBRARY -> com.seven.play7.ui.theme.IconArea.LIBRARY
                NavTab.MORE -> com.seven.play7.ui.theme.IconArea.APP
            }
            val paint = com.seven.play7.ui.theme.iconPaint(area, position, NavTab.entries.size, primary = active)
            Column(
                Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (active) paint.tint.copy(alpha = 0.12f) else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onSelect(tab) }
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    if (active) tab.filled else tab.outlined,
                    contentDescription = tab.label,
                    tint = if (active) paint.tint else c.textSecondary,
                    modifier = Modifier.size(24.dp),
                )
                Box(Modifier.height(2.dp))
                Text(
                    tab.label,
                    color = if (active) paint.tint else c.textSecondary,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
