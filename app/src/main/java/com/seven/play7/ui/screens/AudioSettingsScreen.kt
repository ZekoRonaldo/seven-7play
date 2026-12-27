package com.seven.play7.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.seven.play7.R
import com.seven.play7.nav.Routes
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.components.SectionHeader
import com.seven.play7.ui.components.SettingRow
import com.seven.play7.ui.theme.SevenIcons

/**
 * The audio configuration: the equalizer and the audio effects, together under Audio.
 *
 * They used to sit on different screens in Settings, one under "Audio" and one under "Audio
 * Engine", which is why they read as two unrelated things and why the duplicate on the More
 * screen was hard to see. Both rows here name the screen they open.
 */
@Composable
fun AudioSettingsScreen(nav: NavHostController) {
    AudioSettingsContent(
        onBack = { nav.popBackStack() },
        onEqualizer = { nav.navigate(Routes.EQUALIZER) },
        onEffects = { nav.navigate(Routes.EFFECTS) },
    )
}

/** Stateless body, so a frame can draw it without a navigator. */
@Composable
fun AudioSettingsContent(
    onBack: () -> Unit,
    onEqualizer: () -> Unit,
    onEffects: () -> Unit,
) {
    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(
                title = stringResource(R.string.audio),
                onBack = onBack,
            )
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                SectionHeader(stringResource(R.string.audio))
                SettingCard {
                    SettingRow(
                        SevenIcons.Equalizer,
                        stringResource(R.string.equalizer),
                        stringResource(R.string.presets_and_bands),
                        onClick = onEqualizer,
                    )
                }
                SettingCard {
                    SettingRow(
                        SevenIcons.AudioEffects,
                        stringResource(R.string.audio_effects),
                        stringResource(R.string.surround_bass_balance),
                        onClick = onEffects,
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
