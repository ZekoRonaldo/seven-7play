package com.seven.play7.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.compose.runtime.remember
import com.seven.play7.data.AudioFileInfo
import com.seven.play7.data.formatDuration
import com.seven.play7.data.formatSampleRate
import com.seven.play7.data.formatSize
import com.seven.play7.ui.components.Artwork
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.viewmodel.LibraryViewModel
import com.seven.play7.R

@Composable
fun AudioInfoScreen(nav: NavHostController, trackId: Long) {
    val c = AuroraTheme.colors
    val vm: LibraryViewModel = hiltViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val track = state.tracks.firstOrNull { it.id == trackId }
    AudioInfoContent(track = track, onBack = { nav.popBackStack() })
}

/** Stateless Audio Info body. */
@Composable
fun AudioInfoContent(track: com.seven.play7.data.Track?, onBack: () -> Unit) {
    val c = AuroraTheme.colors
    val fileInfo = remember(track?.id) { track?.let { AudioFileInfo.read(it.path, it.mimeType) } }

    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            // The crop draws a faint three-dot in this bar, but this screen has nothing to
            // put behind it. An icon that opens nothing is worse than no icon, so it is gone
            // rather than invented, and the difference from the crop is deliberate.
            AuroraTopBar(
                title = stringResource(R.string.audio_info_2),
                onBack = onBack,
            )
            if (track == null) {
                EmptyState(stringResource(R.string.track_not_found), stringResource(R.string.this_file_is_no_longer_in_your_library))
            } else {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Artwork(track.artworkUri, size = 220.dp, radius = 18.dp)
                    Spacer(Modifier.height(14.dp))
                    Text(track.title, color = c.textPrimary, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(track.displayArtist, color = c.textSecondary, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(18.dp))
                    InfoRow(Icons.Rounded.AudioFile, stringResource(R.string.info_file_name), track.path.substringAfterLast('/'))
                    InfoRow(Icons.Rounded.SdStorage, stringResource(R.string.info_file_size), formatSize(track.sizeBytes))
                    InfoRow(Icons.Rounded.Schedule, stringResource(R.string.info_duration), formatDuration(track.durationMs))
                    val bitrate = fileInfo?.bitrate?.takeIf { it > 0 } ?: track.bitrate
                    InfoRow(
                        Icons.Rounded.Speed,
                        stringResource(R.string.info_bitrate),
                        if (bitrate > 0) stringResource(R.string.kbps_value, bitrate / 1000) else stringResource(R.string.info_unknown),
                    )
                    InfoRow(Icons.Rounded.GraphicEq, stringResource(R.string.info_sample_rate), formatSampleRate(fileInfo?.sampleRate ?: 0))
                    InfoRow(
                        Icons.Rounded.Waves,
                        stringResource(R.string.info_format),
                        describeFormat(
                            fileInfo?.mime.orEmpty().ifBlank { track.mimeType },
                            track.path,
                            stringResource(R.string.info_unknown),
                        ),
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

private fun describeFormat(mime: String, path: String, unknown: String): String = when {
    mime.contains("mpeg", true) || path.endsWith(".mp3", true) -> "MPEG-1 Layer III"
    mime.contains("mp4a", true) || path.endsWith(".m4a", true) || path.endsWith(".aac", true) -> "AAC"
    mime.contains("flac", true) || path.endsWith(".flac", true) -> "FLAC"
    mime.contains("ogg", true) || path.endsWith(".ogg", true) -> "Ogg Vorbis"
    mime.contains("opus", true) || path.endsWith(".opus", true) -> "Opus"
    mime.contains("wav", true) || path.endsWith(".wav", true) -> "WAV PCM"
    mime.isNotBlank() -> mime
    else -> path.substringAfterLast('.', "").uppercase().ifBlank { unknown }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    val c = AuroraTheme.colors
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        // The crop sets each icon in a rounded tile, the same tile as a settings row.
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(c.textPrimary.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = c.textPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.size(16.dp))
        Column {
            Text(label, color = c.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            Text(value, color = c.textSecondary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
