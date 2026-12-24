package com.seven.play7.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.seven.play7.BuildConfig
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraLogo
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.components.GlassCard
import com.seven.play7.ui.components.GradientButton
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.R

@Composable
fun AboutScreen(nav: NavHostController) {
    val context = LocalContext.current
    AboutContent(
        onBack = { nav.popBackStack() },
        onCheckForUpdates = {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, android.net.Uri.parse(RELEASES_URL))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        },
    )
}

/** Stateless About body. */
@Composable
fun AboutContent(onBack: () -> Unit, onCheckForUpdates: () -> Unit) {
    val c = AuroraTheme.colors
    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(title = stringResource(R.string.about), onBack = onBack)
            // The design sets the whole block on one large glass panel.
            GlassCard(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                radius = 28.dp,
            ) {
              Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Spacer(Modifier.height(10.dp))
                AuroraLogo(size = 130.dp)
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.seven_7play), color = c.textPrimary, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.version_number, BuildConfig.VERSION_NAME), color = c.textSecondary, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.a_powerful_and_beautiful_music_player_fo),
                    color = c.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(22.dp))
                FeatureChip(Icons.Rounded.Code, stringResource(R.string.open_source))
                Spacer(Modifier.height(10.dp))
                FeatureChip(Icons.Rounded.Block, stringResource(R.string.no_ads))
                Spacer(Modifier.height(10.dp))
                FeatureChip(Icons.Rounded.Favorite, stringResource(R.string.built_with_u2764_ufe0f))
                Spacer(Modifier.height(22.dp))
                GradientButton(text = stringResource(R.string.check_for_updates), height = 56.dp, onClick = onCheckForUpdates)
                Spacer(Modifier.height(24.dp))
              }
            }
        }
    }
}

private const val RELEASES_URL = "https://github.com/ZekoRonaldo/seven-7play/releases"

@Composable
private fun FeatureChip(icon: ImageVector, label: String) {
    val c = AuroraTheme.colors
    GlassCard(Modifier.fillMaxWidth().height(52.dp), radius = 26.dp) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(26.dp).clip(CircleShape).background(c.accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = c.accent, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.size(14.dp))
            Text(label, color = c.textPrimary, style = MaterialTheme.typography.titleMedium)
        }
    }
}
