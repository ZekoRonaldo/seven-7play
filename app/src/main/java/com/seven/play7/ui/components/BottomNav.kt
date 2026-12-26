package com.seven.play7.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.seven.play7.R
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.theme.SevenIcon
import com.seven.play7.ui.theme.SevenIconTile
import com.seven.play7.ui.theme.SevenIcons

enum class NavTab(@StringRes val labelRes: Int, val icon: SevenIcon) {
    HOME(R.string.home, SevenIcons.Home),
    SEARCH(R.string.search, SevenIcons.Search),
    LIBRARY(R.string.library, SevenIcons.Library),
    MORE(R.string.more, SevenIcons.More),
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
        NavTab.entries.forEach { tab ->
            val active = tab == selected
            // An equal share of the bar each, so a large system font on a narrow
            // phone shrinks the label instead of pushing the last tab off the edge.
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (active) tab.icon.top.copy(alpha = 0.16f) else Color.Transparent)
                    .clickable { onSelect(tab) }
                    .padding(horizontal = 2.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // The same icon object as the rows, at the size the bar needs.
                // An inactive tab keeps its colour but steps back.
                SevenIconTile(
                    icon = tab.icon,
                    size = 32.dp,
                    modifier = Modifier.alpha(if (active) 1f else 0.72f),
                )
                Box(Modifier.height(4.dp))
                com.seven.play7.ui.screens.FittedText(
                    text = stringResource(tab.labelRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) tab.icon.top else c.textSecondary,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                )
            }
        }
    }
}
