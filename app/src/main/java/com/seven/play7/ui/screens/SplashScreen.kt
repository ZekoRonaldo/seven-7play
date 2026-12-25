package com.seven.play7.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seven.play7.ui.components.AuroraLogo
import com.seven.play7.ui.components.WaveLandscape
import com.seven.play7.ui.theme.AuroraTheme
import kotlinx.coroutines.delay
import com.seven.play7.R

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val c = AuroraTheme.colors
    LaunchedEffect(Unit) {
        delay(1_600)
        onDone()
    }
    val transition = rememberInfiniteTransition(label = stringResource(R.string.waves))
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(tween(6_000, easing = LinearEasing), RepeatMode.Restart),
        label = stringResource(R.string.phase),
    )
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(c.bgTop, c.bgBottom, c.playerTop, c.playerBottom),
                        startY = 0f,
                        endY = 1900f,
                    )
                )
        )
        Column(
            Modifier.fillMaxSize().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.height(200.dp))
            AuroraLogo(size = 150.dp)
            Box(Modifier.height(26.dp))
            Text(stringResource(R.string.seven_7play),
                color = c.textPrimary,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
            )
            Box(Modifier.height(6.dp))
            Text(stringResource(R.string.feel_the_music), color = c.textSecondary, style = MaterialTheme.typography.titleMedium)
            Box(Modifier.weight(1f))
            // The mesh runs to the bottom edge of the screen and dissolves into the navy,
            // with the spinner and the loading line over it, as his crop shows. A box that
            // stopped short left a hard horizontal cut across the whole width.
            Box(Modifier.fillMaxWidth().weight(2f)) {
                WaveLandscape(
                    colors = listOf(Color(0xFF5AB8FF), Color(0xFF9B7BFF), Color(0xFFFF6FB5)),
                    modifier = Modifier.align(Alignment.BottomCenter),
                    height = 460.dp,
                    phase = phase,
                    amplitude = 0.8f,
                    fadeBottom = c.playerBottom,
                )
                Column(
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 44.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(34.dp),
                    )
                    Box(Modifier.height(20.dp))
                    Text(stringResource(R.string.loading_your_library), color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
