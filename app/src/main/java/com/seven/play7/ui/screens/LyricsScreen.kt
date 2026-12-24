package com.seven.play7.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.data.LyricsLoader
import com.seven.play7.data.formatDuration
import com.seven.play7.ui.components.Artwork
import com.seven.play7.ui.components.AuroraSlider
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.components.IconCircle
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.viewmodel.LibraryViewModel
import com.seven.play7.ui.viewmodel.PlayerViewModel
import javax.inject.Inject
import com.seven.play7.R

@Composable
fun LyricsScreen(nav: NavHostController) {
    val playerVm: PlayerViewModel = hiltViewModel()
    val libraryVm: LibraryViewModel = hiltViewModel()
    val player by playerVm.state.collectAsStateWithLifecycle()
    val library by libraryVm.state.collectAsStateWithLifecycle()
    val track = library.tracks.firstOrNull { it.id == player.trackId }
    val context = androidx.compose.ui.platform.LocalContext.current
    val loader = remember { LyricsLoader() }
    val lyrics = remember(track?.id) { track?.let { loader.load(it) } }

    LyricsContent(
        track = track,
        lyrics = lyrics,
        positionMs = player.positionMs,
        durationMs = player.durationMs,
        onBack = { nav.popBackStack() },
        onQueue = { nav.navigate(com.seven.play7.nav.Routes.QUEUE) },
        onShare = { track?.let { com.seven.play7.ui.components.shareTrack(context, it) } },
        onSeek = { playerVm.seekTo(it) },
    )
}

@Composable
fun LyricsContent(
    track: com.seven.play7.data.Track?,
    lyrics: com.seven.play7.data.Lyrics?,
    positionMs: Long,
    durationMs: Long,
    onBack: () -> Unit,
    onQueue: () -> Unit,
    onShare: () -> Unit,
    onSeek: (Long) -> Unit,
) {
    val c = AuroraTheme.colors
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(c.bgTop, Color(0xFFB9A6F2), c.playerBottom))
        )
    ) {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(title = stringResource(R.string.lyrics), onBack = onBack)
            if (track == null) {
                EmptyState(stringResource(R.string.nothing_playing), stringResource(R.string.start_a_song_to_see_its_lyrics))
                return@Column
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Artwork(track.artworkUri, size = 180.dp, radius = 18.dp)
                Spacer(Modifier.height(10.dp))
                Text(track.title, color = c.textPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(track.displayArtist, color = c.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(10.dp))
            if (lyrics == null || lyrics.lines.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.no_lyrics_found),
                    subtitle = stringResource(R.string.add_a_lrc_file_beside_the_song_or_embed_),
                )
            } else {
                val currentIndex = if (lyrics.synced) {
                    lyrics.lines.indexOfLast { it.timeMs <= positionMs }.coerceAtLeast(0)
                } else -1
                val listState = rememberLazyListState()
                LaunchedEffect(currentIndex) {
                    if (currentIndex >= 0) listState.animateScrollToItem(currentIndex)
                }
                LazyColumn(
                    Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp),
                    state = listState,
                    verticalArrangement = Arrangement.Center,
                ) {
                    items(lyrics.lines.size) { index ->
                        val line = lyrics.lines[index]
                        val active = index == currentIndex
                        Text(
                            line.text,
                            color = if (active) Color.White else Color.White.copy(alpha = 0.55f),
                            style = if (active) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleMedium,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        )
                    }
                }
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                AuroraSlider(
                    value = positionMs.toFloat().coerceIn(0f, durationMs.coerceAtLeast(1).toFloat()),
                    onValueChange = { onSeek(it.toLong()) },
                    range = 0f..durationMs.coerceAtLeast(1).toFloat(),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatDuration(positionMs), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
                    Text(formatDuration(durationMs), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    IconCircle(Icons.Rounded.QueueMusic, tint = Color.White, background = Color.White.copy(alpha = 0.14f), onClick = onQueue)
                    IconCircle(
                        Icons.Rounded.Share,
                        tint = Color.White,
                        background = Color.White.copy(alpha = 0.14f),
                        onClick = onShare,
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
