package com.seven.play7.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.theme.LocalBlurEnabled

/** Full-screen aurora gradient with soft pink / blue glows behind everything. */
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = AuroraTheme.colors
    val blur = LocalBlurEnabled.current
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(c.bgTop, c.bgBottom)))
        )
        Box(
            Modifier
                .fillMaxSize()
                .then(if (blur) Modifier.blur(90.dp) else Modifier)
                .background(
                    Brush.radialGradient(
                        colors = listOf(c.glowA.copy(alpha = 0.85f), Color.Transparent),
                        center = Offset(80f, 120f),
                        radius = 900f,
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .then(if (blur) Modifier.blur(110.dp) else Modifier)
                .background(
                    Brush.radialGradient(
                        colors = listOf(c.glowB.copy(alpha = 0.75f), Color.Transparent),
                        center = Offset(700f, 1500f),
                        radius = 1000f,
                    )
                )
        )
        content()
    }
}
