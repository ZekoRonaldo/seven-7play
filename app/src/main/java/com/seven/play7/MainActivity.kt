package com.seven.play7

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seven.play7.data.AppSettings
import com.seven.play7.nav.SevenNavHost
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.screens.LaunchIntro
import com.seven.play7.ui.screens.LaunchIntroState
import com.seven.play7.ui.theme.Seven7PlayTheme
import com.seven.play7.ui.theme.rememberArtworkAccent
import com.seven.play7.ui.theme.rememberSystemAccent
import com.seven.play7.ui.theme.Tokens
import com.seven.play7.ui.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @javax.inject.Inject lateinit var playbackErrors: com.seven.play7.playback.PlaybackErrors

    private val requestPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        maybeRequestPermissions(recreated = savedInstanceState != null)
        setContent {
            val settingsVm: SettingsViewModel = hiltViewModel()
            val settings by settingsVm.settings.collectAsStateWithLifecycle()
            // Dynamic Color takes its accent from the cover of the track that is
            // playing, so the switch changes the app while music plays.
            val playerVm: com.seven.play7.ui.viewmodel.PlayerViewModel = hiltViewModel()
            val libraryVm: com.seven.play7.ui.viewmodel.LibraryViewModel = hiltViewModel()
            val player by playerVm.state.collectAsStateWithLifecycle()
            val library by libraryVm.state.collectAsStateWithLifecycle()
            val playingArt = library.tracks.firstOrNull { it.id == player.trackId }?.artworkUri
            val fromArt = rememberArtworkAccent(settings.dynamicColor, playingArt)
            // The cover wins when there is one; otherwise the wallpaper palette from the
            // platform, so the switch visibly changes the app on a library with no art at
            // all, which is his whole library.
            val fromSystem = rememberSystemAccent(
                enabled = settings.dynamicColor,
                dark = settings.theme == com.seven.play7.ui.theme.AuroraThemeName.DARK_NEON,
            )
            val chosen = Tokens.accentSwatches.getOrElse(settings.accentIndex) { Tokens.AccentViolet }
            Seven7PlayTheme(
                theme = settings.theme,
                accent = fromArt ?: fromSystem ?: chosen,
                fontScale = settings.fontScale,
                roundedCorners = settings.roundedCorners,
                blurEnabled = settings.blurEffect,
                showAlbumArt = settings.showAlbumArt,
            ) {
                // The gradient lives behind the navigation host, not inside each
                // destination, so swapping screens never shows a bare frame first.
                // The opening plays on a cold start only: once per process, so coming back
                // from the background, or rotating the phone, goes straight to the app.
                var showIntro by remember { mutableStateOf(!LaunchIntroState.played) }
                LaunchedEffect(Unit) { LaunchIntroState.played = true }
                val snackbar = remember { SnackbarHostState() }
                LaunchedEffect(Unit) {
                    playbackErrors.messages.collect { snackbar.showSnackbar(it) }
                }
                AuroraBackground {
                    // The window is edge to edge, so every screen would otherwise
                    // draw its title under the status bar. One inset here covers
                    // all of them; the gradient still fills the whole window.
                    Box(Modifier.fillMaxSize()) {
                        SevenNavHost(Modifier.windowInsetsPadding(WindowInsets.systemBars))
                        // Anything that goes wrong while playing or scanning says
                        // so here, over whatever screen he is on.
                        SnackbarHost(
                            hostState = snackbar,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(WindowInsets.systemBars)
                                .padding(16.dp),
                        )
                        // Over a screen that is already building behind it, so the fade
                        // reveals the app rather than a spinner.
                        if (showIntro) {
                            LaunchIntro(onDone = { showIntro = false })
                        }
                    }
                }
            }
        }
    }

    private fun maybeRequestPermissions(recreated: Boolean) {
        val audio = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        val granted = checkSelfPermission(audio) == PackageManager.PERMISSION_GRANTED
        val prefs = getSharedPreferences(PERMISSION_PREFS, MODE_PRIVATE)
        val askedBefore = prefs.getBoolean(KEY_ASKED_AUDIO, false)

        // A permanent denial cannot be asked again: the system shows no dialog and
        // the request silently does nothing. The screens offer Open settings for
        // that case, so asking here would only be noise.
        if (!shouldAskForAudioPermission(
                isRecreation = recreated,
                granted = granted,
                askedBefore = askedBefore,
                canAskAgain = shouldShowRequestPermissionRationale(audio),
            )
        ) {
            return
        }

        prefs.edit().putBoolean(KEY_ASKED_AUDIO, true).apply()
        val wanted = buildList {
            if (!granted) add(audio)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (wanted.isNotEmpty()) requestPermissions.launch(wanted.toTypedArray())
    }

    private companion object {
        const val PERMISSION_PREFS = "permissions"
        const val KEY_ASKED_AUDIO = "asked_audio"
    }
}

/**
 * When to show the system permission dialog.
 *
 * Rotating the phone re-runs onCreate, and asking again there would put the dialog
 * back over a screen the person has already answered. Once the system will not show
 * a dialog any more (a permanent denial), asking is pointless: the screens point at
 * Settings instead.
 */
internal fun shouldAskForAudioPermission(
    isRecreation: Boolean,
    granted: Boolean,
    askedBefore: Boolean,
    canAskAgain: Boolean,
): Boolean {
    if (isRecreation) return false
    if (granted) return false
    if (askedBefore && !canAskAgain) return false
    return true
}
