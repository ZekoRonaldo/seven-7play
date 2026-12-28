package com.seven.play7.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.seven.play7.data.formatDuration
import com.seven.play7.nav.Routes
import com.seven.play7.ui.components.LiveBackground
import com.seven.play7.ui.components.LiveBackgroundDim
import com.seven.play7.ui.components.LiveBackgroundLayer
import com.seven.play7.ui.components.WaveformSeekBar
import com.seven.play7.ui.components.liveBackgroundScrim
import com.seven.play7.ui.components.IconCircle
import com.seven.play7.ui.components.PillButton
import com.seven.play7.ui.components.GradientButton
import com.seven.play7.ui.components.SleepTimerCustomRow
import com.seven.play7.ui.components.WaveLandscape
import com.seven.play7.ui.components.sleepChosenSeconds
import com.seven.play7.ui.components.sleepStartLabel
import com.seven.play7.ui.components.sleepClock
import com.seven.play7.ui.components.sleepLengthLabel
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.data.Track
import com.seven.play7.playback.PlayerUiState
import com.seven.play7.playback.SleepTimerMode
import com.seven.play7.playback.SleepTimerState
import com.seven.play7.ui.viewmodel.LibraryViewModel
import com.seven.play7.ui.viewmodel.PlayerViewModel
import androidx.compose.ui.res.stringResource
import com.seven.play7.R

@Composable
fun NowPlayingScreen(nav: NavHostController, onCollapse: () -> Unit) {
    val playerVm: PlayerViewModel = hiltViewModel()
    val libraryVm: LibraryViewModel = hiltViewModel()
    val player by playerVm.state.collectAsStateWithLifecycle()
    val library by libraryVm.state.collectAsStateWithLifecycle()
    val track = library.tracks.firstOrNull { it.id == player.trackId }
    val settingsVm: com.seven.play7.ui.viewmodel.SettingsViewModel = hiltViewModel()
    val settings by settingsVm.settings.collectAsStateWithLifecycle()
    // What plays behind the screen: off, the eagle that ships with the app, or a clip he
    // picked from the phone.
    val liveBackground = LiveBackground.parse(settings.liveBackground)
    // Live band levels from the audio pipeline, so the wave follows the music itself.
    val levels by playerVm.levels.collectAsStateWithLifecycle()
    // The beat envelope and the track's own shape, both from the same pipeline.
    val beat by playerVm.beat.collectAsStateWithLifecycle()
    val waveform by playerVm.waveform.collectAsStateWithLifecycle()
    val sleep by playerVm.sleep.collectAsStateWithLifecycle()
    // The line the song is on, from the same lyrics the Lyrics screen reads.
    val lyrics = remember(track?.id) { track?.let { com.seven.play7.data.LyricsLoader().load(it) } }
    val lyricIndex = if (lyrics != null && lyrics.synced && lyrics.lines.isNotEmpty()) {
        lyrics.lines.indexOfLast { it.timeMs <= player.positionMs }.coerceAtLeast(0)
    } else {
        -1
    }
    NowPlayingContent(
        player = player,
        track = track,
        liveBackground = liveBackground,
        waveLevels = levels,
        beat = beat,
        waveform = waveform,
        waveStyle = com.seven.play7.ui.components.WaveStyle.of(settings.waveStyle),
        // The switch in Appearance turns the line off; when it is off the screen is
        // exactly the playing screen it was before the lyric line existed.
        lyricLine = if (settings.lyricLine) lyrics?.lines?.getOrNull(lyricIndex)?.text else null,
        nextLyricLine = if (settings.lyricLine) lyrics?.lines?.getOrNull(lyricIndex + 1)?.text else null,
        sleep = sleep,
        onSleepStart = { playerVm.startSleepTimer(it) },
        onSleepEndOfTrack = { playerVm.startSleepTimer(0, endOfTrack = true) },
        onSleepCancel = { playerVm.cancelSleepTimer() },
        onCollapse = onCollapse,
        onQueue = { nav.navigate(Routes.QUEUE) },
        onLyrics = { nav.navigate(Routes.LYRICS) },
        onInfo = { track?.let { nav.navigate(Routes.audioInfo(it.id)) } },
        onEqualizer = { nav.navigate(Routes.EQUALIZER) },
        onToggle = { playerVm.toggle() },
        onNext = { playerVm.next() },
        onPrevious = { playerVm.previous() },
        onSeek = { playerVm.seekTo(it) },
        onShuffle = { playerVm.toggleShuffle() },
        onRepeat = { playerVm.cycleRepeat() },
    )
}

/** Stateless Now Playing body. */
/**
 * The cover as a card over the moving background.
 *
 * It sits in the same slot the note mark uses, below the two top buttons and above the title,
 * so the title, the waveform and the controls do not move when a background is switched on.
 * Sized from the smaller of two limits, so it never runs into the top bar on a short screen
 * and never fills the width on a tall one: there has to be background visible around it for
 * any of this to be worth doing. A track with no art gets the same card with the note mark
 * inside it, so the layout does not jump between tracks.
 */
@Composable
private fun BackgroundArtCard(size: androidx.compose.ui.unit.Dp, artModel: Any?) {
    if (size <= 0.dp) return
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier
            .size(size)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape),
        contentAlignment = Alignment.Center,
    ) {
        if (artModel != null) {
            AsyncImage(
                model = artModel,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.30f),
                modifier = Modifier.fillMaxSize(0.42f),
            )
        }
    }
}

@Composable
fun NowPlayingContent(
    player: PlayerUiState,
    track: Track?,
    onCollapse: () -> Unit,
    onQueue: () -> Unit,
    onLyrics: () -> Unit,
    onInfo: () -> Unit,
    onEqualizer: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    // A frame can hand in its own cover; the app passes nothing and the track's
    // artwork is used.
    artwork: Any? = null,
    waveLevels: FloatArray? = null,
    // How hard the last beat is ringing, and the track's own shape for the seek bar. A frame
    // can hand both in; the app passes what the audio pipeline and the decoder produced.
    beat: Float = 0f,
    waveform: FloatArray? = null,
    waveStyle: com.seven.play7.ui.components.WaveStyle = com.seven.play7.ui.components.WaveStyle.AURORA,
    lyricLine: String? = null,
    nextLyricLine: String? = null,
    // The moving background. Off by default here so a frame, a preview or a test that
    // does not ask for one is exactly the screen it was before.
    liveBackground: LiveBackground = LiveBackground.Off,
    // The one sleep timer, from the shared controller, so this button and Settings agree.
    sleep: SleepTimerState = SleepTimerState(),
    onSleepStart: (Long) -> Unit = {},
    onSleepEndOfTrack: () -> Unit = {},
    onSleepCancel: () -> Unit = {},
) {
    val c = AuroraTheme.colors
    var showSleepPicker by remember { mutableStateOf(false) }
    var visualiserExpanded by remember { mutableStateOf(false) }
    val duration = if (player.durationMs > 0) player.durationMs else (track?.durationMs ?: 0L)

    val showArt = track != null && com.seven.play7.ui.theme.LocalShowAlbumArt.current
    val artModel = artwork ?: track?.artworkUri
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(c.playerTop, c.playerBottom)))) {
        // The moving background, when he has one. The clip is dimmed twice: a flat wash,
        // then the scrim, which is light at the top so the picture reads and heavy from the
        // title down so white text keeps its contrast over the brightest frame of the clip.
        val backgroundOn = !liveBackground.isOff
        if (backgroundOn) {
            LiveBackgroundLayer(liveBackground, playing = player.isPlaying)
            Box(Modifier.fillMaxSize().background(LiveBackgroundDim))
            Box(Modifier.fillMaxSize().background(liveBackgroundScrim()))
        } else {
            // The art slot is never empty navy: the same low-contrast note mark the tiles use
            // sits in it, large and quiet. It is drawn first, so a cover that loads covers it,
            // and a track with no cover, or a cover the phone cannot read, shows it instead of
            // a blank half-screen. That is the normal case for a library with no embedded art.
            Box(
                Modifier.fillMaxWidth().fillMaxHeight(0.40f),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.MusicNote,
                    contentDescription = null,
                    // The art slot behind this mark is darker on the playing screen than it was
                    // in 1.0.13, so the same 7% tint read fainter there. 10% puts the mark back
                    // at the strength he approved without turning it into a graphic.
                    tint = Color.White.copy(alpha = 0.10f),
                    modifier = Modifier.size(148.dp),
                )
            }
        }
        // With a moving background on, the cover stops being the whole screen and becomes a
        // card sitting on the clip. A background you cannot see is not a background, and a
        // full-bleed cover hides it completely on every track that has art, which is most of
        // his library. With the background off, nothing here changes: the cover still fills
        // the screen under its own scrim, exactly as it does today.
        if (!backgroundOn && showArt && artModel != null) {
            // Full-bleed art: the cover fills the screen and the scrim fades it to
            // navy. Nothing ends part way down, so there is no edge anywhere, and
            // with no cover the screen is one plain gradient.
            AsyncImage(
                model = artModel,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.34f to Color.Transparent,
                            0.62f to c.playerTop.copy(alpha = 0.72f),
                            0.80f to c.playerTop,
                            1.0f to c.playerTop,
                        )
                    )
            )
        }
        // His crop runs cool cyan on the left into white at the centre and warm orange-red on
        // the right; that spread is what makes it read as lit. His surface stays saturated
        // blue-violet with a white-hot core, so the surface gradient carries no white stop:
        // the white belongs to the core. The expanded visualiser uses the same four colours.
        val waveColors = listOf(
            Color(0xFF3FB6FF), Color(0xFF8C71FC), Color(0xFFFF7BD1), Color(0xFFFF8A4C),
        )
        // The mockup's wave, and the only one on this screen. It moves while the
        // track plays and holds still when it is paused; its height follows the
        // position through the song. Real spectrum data would need the
        // RECORD_AUDIO permission, which this app does not ask for.
        val wave = rememberInfiniteTransition(label = "playerWave")
        val running by wave.animateFloat(
            initialValue = 0f,
            targetValue = (2 * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "wavePhase",
        )
        // The phase is remembered rather than written during composition, so the
        // wave holds where it stopped when he pauses instead of snapping back.
        var held by remember { mutableFloatStateOf(0f) }
        LaunchedEffect(player.isPlaying, running) { if (player.isPlaying) held = running }
        val swell = if (player.isPlaying) {
            0.16f + 0.05f * kotlin.math.sin((player.positionMs / 1000f) * 0.35f)
        } else {
            0.10f
        }
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                IconCircle(Icons.Rounded.KeyboardArrowDown, tint = Color.White, onClick = onCollapse)
                Spacer(Modifier.weight(1f))
                IconCircle(Icons.Rounded.MoreVert, tint = Color.White, onClick = onQueue)
            }
            // The flexible space between the top bar and the title. With a moving background
            // this is where the cover sits as a card, so the card is sized by the room that is
            // actually left instead of by a fraction of the screen: on a short phone a fraction
            // ran into the title, which is the one thing this must never do.
            if (backgroundOn) {
                BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    val cardSize = minOf(maxWidth * 0.66f, maxHeight)
                    BackgroundArtCard(size = cardSize, artModel = if (showArt) artModel else null)
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
            Text(
                track?.title ?: player.title.ifBlank { stringResource(R.string.nothing_playing) },
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                track?.displayArtist ?: player.artist,
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(22.dp))
            // The seek bar is the track's own shape: the real waveform from the decoder, with
            // the played part tinted. Until it is ready, or if the file cannot be decoded, it
            // draws the flat line, so the bar is never empty and never blocks.
            WaveformSeekBar(
                value = player.positionMs.toFloat().coerceIn(0f, duration.toFloat().coerceAtLeast(1f)),
                onValueChange = { onSeek(it.toLong()) },
                range = 0f..duration.toFloat().coerceAtLeast(1f),
                waveform = waveform,
                colors = Color(0xFFA94FF6) to Color(0xFF7B5BFF),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatDuration(player.positionMs), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
                Text(formatDuration(duration), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(18.dp))
            BoxWithConstraints(Modifier.fillMaxWidth()) {
            // The timer button on the right needs a matching gap on the left, or the play
            // button stops being centred. On a narrow phone that gap was what pushed the timer
            // off the edge, so it is the first thing to give way.
            val leadingGap = if (maxWidth < 370.dp) 0.dp else 40.dp
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.size(leadingGap))
                IconCircle(
                    Icons.Rounded.Shuffle,
                    tint = if (player.shuffle) c.seekAccentColor() else Color.White,
                    onClick = onShuffle,
                )
                IconCircle(Icons.Rounded.SkipPrevious, tint = Color.White, size = 48.dp, onClick = onPrevious)
                Box(
                    Modifier.size(78.dp).clip(CircleShape).background(Color.White).clickable { onToggle() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (player.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(if (player.isPlaying) R.string.pause else R.string.play),
                        tint = c.playerTop,
                        modifier = Modifier.size(36.dp),
                    )
                }
                IconCircle(Icons.Rounded.SkipNext, tint = Color.White, size = 48.dp, onClick = onNext)
                IconCircle(
                    if (player.repeatMode == androidx.media3.common.Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    tint = if (player.repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF) c.seekAccentColor() else Color.White,
                    onClick = onRepeat,
                )
                // Sleep timer, where he is when he wants it. It shows the countdown once it
                // is running, and it is the same timer Settings shows.
                Box(
                    Modifier.size(40.dp).clip(CircleShape)
                        .background(if (sleep.mode != SleepTimerMode.OFF) c.accent.copy(alpha = 0.20f) else Color.Transparent)
                        .testTag("sleep_timer_button")
                        .clickable { showSleepPicker = true },
                    contentAlignment = Alignment.Center,
                ) {
                    if (sleep.remainingMs > 0) {
                        Text(
                            sleepClock(sleep.remainingMs),
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    } else {
                        Icon(
                            Icons.Rounded.Bedtime,
                            contentDescription = stringResource(R.string.sleep_timer),
                            tint = if (sleep.mode != SleepTimerMode.OFF) c.seekAccentColor() else Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
            }
            // The lyric line sits just above the visualiser, styled for this screen.
            if (!lyricLine.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                LyricBlock(lyricLine, nextLyricLine)
            }
            // The landscape fills everything under the controls and runs off the bottom
            // edge, so the empty navy stretch he flagged is gone.
            WaveLandscape(
                // Tapping the wave is how it fills the screen; tapping it again comes back.
                modifier = Modifier.testTag("visualiser").clickable { visualiserExpanded = true },
                colors = waveColors,
                height = 320.dp,
                phase = held,
                amplitude = swell,
                levels = waveLevels,
                style = waveStyle,
                beat = beat,
                // It sits on glass: the surface mirrored faintly underneath it.
                reflection = true,
                reflectionHeight = 72.dp,
            )
        }
        if (showSleepPicker) {
            SleepTimerPicker(
                sleep = sleep,
                onStart = { seconds ->
                    onSleepStart(seconds)
                    showSleepPicker = false
                },
                onEndOfTrack = {
                    onSleepEndOfTrack()
                    showSleepPicker = false
                },
                onCancelTimer = {
                    onSleepCancel()
                    showSleepPicker = false
                },
                onDismiss = { showSleepPicker = false },
            )
        }
        // Tapping the wave fills the screen with it: the same style, the same palette, the
        // lyric line over it, and nothing else. Tapping anywhere brings the screen back.
        if (visualiserExpanded) {
            BoxWithConstraints(
                Modifier.fillMaxSize()
                    .background(Brush.verticalGradient(listOf(c.playerTop, c.playerBottom)))
                    .clickable { visualiserExpanded = false }
            ) {
                WaveLandscape(
                    colors = waveColors,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    height = maxHeight * 0.82f,
                    phase = held,
                    amplitude = swell,
                    levels = waveLevels,
                    style = waveStyle,
                    beat = beat,
                    reflection = true,
                    reflectionHeight = maxHeight * 0.18f,
                )
                Column(Modifier.fillMaxSize().padding(vertical = 40.dp)) {
                    Spacer(Modifier.weight(1.5f))
                    if (!lyricLine.isNullOrBlank()) {
                        LyricBlock(lyricLine, nextLyricLine)
                    }
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/** The current lyric line and the one after it, shared by the screen and the expanded wave. */
@Composable
private fun LyricBlock(lyricLine: String, nextLyricLine: String?) {
    // A lyric line is never cut: it wraps to as many lines as it needs at the design size,
    // and the type steps down only when the line would run past three lines.
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 26.dp)) {
        val measurer = rememberTextMeasurer()
        val width = constraints.maxWidth
        val steps = listOf(
            MaterialTheme.typography.headlineMedium,
            MaterialTheme.typography.titleLarge,
            MaterialTheme.typography.titleMedium,
            MaterialTheme.typography.bodyLarge,
        )
        val fitted = steps.firstOrNull { step ->
            measurer.measure(
                text = lyricLine,
                style = step.copy(fontWeight = FontWeight.Bold),
                maxLines = Int.MAX_VALUE,
                constraints = Constraints(maxWidth = width),
            ).lineCount <= 3
        } ?: steps.last()
        Text(
            lyricLine,
            color = Color.White.copy(alpha = 0.95f),
            style = fitted,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    if (!nextLyricLine.isNullOrBlank()) {
        Spacer(Modifier.height(4.dp))
        Text(
            nextLyricLine,
            color = Color.White.copy(alpha = 0.45f),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp),
        )
    }
}

/** The quick picker behind the timer button: the same timer the Sleep Timer screen drives. */
@Composable
private fun SleepTimerPicker(
    sleep: SleepTimerState,
    onStart: (Long) -> Unit,
    onEndOfTrack: () -> Unit,
    onCancelTimer: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = AuroraTheme.colors
    // The length the sheet starts with: whatever is running, or thirty minutes.
    var picked by remember {
        mutableStateOf(
            if (sleep.mode == SleepTimerMode.COUNTDOWN) {
                (sleep.totalMs / 60_000L).toInt().coerceAtLeast(15)
            } else {
                30
            }
        )
    }
    var customText by remember { mutableStateOf("") }
    Box(
        Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter,
    ) {
            Column(
                Modifier.fillMaxWidth().padding(16.dp)
                    // A tap on the card itself must not fall through to the scrim and close
                    // the picker; only the space around it does that.
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {}
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.verticalGradient(listOf(c.playerTop, c.playerBottom)))
                    .padding(20.dp),
            ) {
                Text(
                    stringResource(R.string.sleep_timer),
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    when (sleep.mode) {
                        SleepTimerMode.OFF -> stringResource(R.string.stop_playback_after)
                        SleepTimerMode.END_OF_TRACK -> stringResource(R.string.end_of_track)
                        SleepTimerMode.COUNTDOWN -> stringResource(
                            R.string.timer_left_clock,
                            sleepLengthLabel(sleep.totalMs),
                            sleepClock(sleep.remainingMs),
                        )
                    },
                    color = Color.White.copy(alpha = 0.65f),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(14.dp))
                // The same five lengths the Sleep Timer screen offers, so the two sheets set the
                // same timer, and the same Custom row underneath them.
                Text(
                    stringResource(R.string.minutes_label),
                    color = Color.White.copy(alpha = 0.55f),
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 30, 45, 60, 90).forEach { minutes ->
                        PillButton(
                            text = "$minutes",
                            selected = customText.isBlank() && picked == minutes,
                            onClick = { customText = ""; picked = minutes },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                SleepTimerCustomRow(
                    text = customText,
                    onText = { customText = it },
                    onDark = true,
                )
                Spacer(Modifier.height(12.dp))
                val chosenSeconds = sleepChosenSeconds(customText, picked)
                GradientButton(
                    text = sleepStartLabel(chosenSeconds),
                    height = 52.dp,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onStart(chosenSeconds) },
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillButton(
                        text = stringResource(R.string.end_of_track),
                        selected = sleep.mode == SleepTimerMode.END_OF_TRACK,
                        onClick = onEndOfTrack,
                        modifier = Modifier.weight(1f),
                    )
                    if (sleep.mode != SleepTimerMode.OFF) {
                        PillButton(
                            text = stringResource(R.string.cancel_timer),
                            selected = false,
                            onClick = onCancelTimer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
}

@Composable
private fun TextLink(text: String, onClick: () -> Unit) {
    Text(
        text,
        color = Color.White.copy(alpha = 0.75f),
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.clickable(onClick = onClick).padding(6.dp),
    )
}

@Composable
private fun com.seven.play7.ui.theme.AuroraColors.seekAccentColor(): Color = com.seven.play7.ui.theme.Tokens.SeekAccent
