package com.seven.play7

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seven.play7.data.AppSettings
import com.seven.play7.nav.SevenNavHost
import com.seven.play7.ui.theme.Seven7PlayTheme
import com.seven.play7.ui.theme.Tokens
import com.seven.play7.ui.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestAudio = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        maybeRequestAudioPermission()
        setContent {
            val settingsVm: SettingsViewModel = hiltViewModel()
            val settings by settingsVm.settings.collectAsStateWithLifecycle()
            Seven7PlayTheme(
                theme = settings.theme,
                accent = Tokens.accentSwatches.getOrElse(settings.accentIndex) { Tokens.AccentViolet },
                fontScale = settings.fontScale,
                roundedCorners = settings.roundedCorners,
                blurEnabled = settings.blurEffect,
            ) {
                SevenNavHost()
            }
        }
    }

    private fun maybeRequestAudioPermission() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (checkSelfPermission(permission) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestAudio.launch(permission)
        }
    }
}
