package com.seven.play7.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seven.play7.ui.theme.AuroraTheme

/**
 * Shared top bar: optional leading icon, a 22 sp SemiBold title, optional trailing actions.
 * Every screen uses this so headers stay identical across the app.
 */
@Composable
fun AuroraTopBar(
    title: String?,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    onLeadingClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    centerTitle: Boolean = false,
) {
    val c = AuroraTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centerTitle) Arrangement.Center else Arrangement.Start,
    ) {
        if (onBack != null || onLeadingClick != null) {
            IconCircle(
                icon = leadingIcon ?: Icons.Rounded.ArrowBack,
                tint = c.textPrimary,
                onClick = onLeadingClick ?: onBack,
            )
        }
        if (title != null) {
            Text(
                title,
                color = c.textPrimary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }
        if (!centerTitle) {
            Box(Modifier.weight(1f))
            trailing?.invoke()
        }
    }
}

@Composable
fun TopBarAction(icon: ImageVector, onClick: () -> Unit, tint: androidx.compose.ui.graphics.Color? = null) {
    val c = AuroraTheme.colors
    IconCircle(icon = icon, tint = tint ?: c.textPrimary, onClick = onClick)
}

val CollapseIcon = Icons.Rounded.KeyboardArrowDown
val SearchIcon = Icons.Rounded.Search
val MoreIcon = Icons.Rounded.MoreVert
