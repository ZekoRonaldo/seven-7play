package com.seven.play7

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seven.play7.data.AppSettings
import com.seven.play7.nav.SevenNavHost
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.theme.Seven7PlayTheme
import com.seven.play7.ui.theme.Tokens
import com.seven.play7.ui.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        maybeRequestPermissions()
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
                // The gradient lives behind the navigation host, not inside each
                // destination, so swapping screens never shows a bare frame first.
                AuroraBackground {
                    // The window is edge to edge, so every screen would otherwise
                    // draw its title under the status bar. One inset here covers
                    // all of them; the gradient still fills the whole window.
                    SevenNavHost(Modifier.windowInsetsPadding(WindowInsets.systemBars))
                }
            }
        }
    }

    private fun maybeRequestPermissions() {
        val audio = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        val wanted = buildList {
            if (checkSelfPermission(audio) != PackageManager.PERMISSION_GRANTED) add(audio)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (wanted.isNotEmpty()) requestPermissions.launch(wanted.toTypedArray())
    }
}
