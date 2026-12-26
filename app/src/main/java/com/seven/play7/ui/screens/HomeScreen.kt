package com.seven.play7.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.data.formatDuration
import com.seven.play7.nav.Routes
import com.seven.play7.ui.components.GradientCard
import com.seven.play7.ui.components.IconCircle
import com.seven.play7.ui.components.NavTab
import com.seven.play7.ui.components.SectionHeader
import com.seven.play7.ui.components.SongRow
import com.seven.play7.ui.components.WaveField
import com.seven.play7.ui.viewmodel.LibraryUiState
import com.seven.play7.data.Track
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.theme.SevenIcons
import com.seven.play7.ui.viewmodel.LibraryViewModel
import com.seven.play7.ui.viewmodel.PlayerViewModel
import java.util.Calendar
import com.seven.play7.R

@Composable
fun HomeScreen(nav: NavHostController, onOpenPlayer: () -> Unit) {
    val libraryVm: LibraryViewModel = hiltViewModel()
    val playerVm: PlayerViewModel = hiltViewModel()
    val state by libraryVm.state.collectAsStateWithLifecycle()
    val recentIds by libraryVm.recentIds.collectAsStateWithLifecycle()
    val mostPlayedIds by libraryVm.mostPlayedIds.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        libraryVm.refresh()
        onPauseOrDispose { }
    }

    val recent = if (recentIds.isNotEmpty()) {
        recentIds.mapNotNull { id -> state.tracks.firstOrNull { it.id == id } }.take(4)
    } else {
        state.tracks.take(3)
    }

    val recentlyAdded = state.tracks.sortedByDescending { it.id }.take(4)
    val mostPlayed = mostPlayedIds.mapNotNull { id -> state.tracks.firstOrNull { it.id == id } }.take(4)

    AuroraScaffold(
        nav = nav,
        selectedTab = NavTab.HOME,
        miniPlayer = { MiniPlayerHost(onOpen = onOpenPlayer) }
    ) {
        HomeContent(
            state = state,
            recent = recent,
            recentlyAdded = recentlyAdded,
            mostPlayed = mostPlayed,
            onPlayFrom = { list, index ->
                libraryVm.recordPlayed(list[index].id)
                playerVm.playQueue(list, index)
                onOpenPlayer()
            },
            onSeeRecentlyAdded = {
                libraryVm.setSortOrder(com.seven.play7.data.SortOrder.DATE_ADDED)
                nav.navigate(Routes.LIBRARY)
            },
            onSeeMostPlayed = {
                libraryVm.setSortOrder(com.seven.play7.data.SortOrder.MOST_PLAYED)
                nav.navigate(Routes.LIBRARY)
            },
            onGenres = { nav.navigate(Routes.LIBRARY_GENRES) },
            onMenu = { nav.navigate(Routes.MORE) },
            onSearch = { nav.navigate(Routes.SEARCH) },
            onSettings = { nav.navigate(Routes.SETTINGS) },
            onLibrary = { nav.navigate(Routes.LIBRARY) },
            onFolders = { nav.navigate(Routes.FOLDERS) },
            onPlaylists = { nav.navigate(Routes.PLAYLISTS) },
            onScan = { libraryVm.refresh() },
            onOpenSettings = {
                runCatching {
                    context.startActivity(
                        android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            .setData(android.net.Uri.parse("package:${context.packageName}"))
                            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            },
            onPlayTrack = { index ->
                libraryVm.recordPlayed(recent[index].id)
                playerVm.playQueue(recent, index)
                onOpenPlayer()
            }
        )
    }
}

/** Stateless Home body: everything it shows arrives as arguments, so it can be rendered in tests. */
@Composable
fun HomeContent(
    state: LibraryUiState,
    recent: List<Track>,
    // Recently Added and Most Played, as real rows on Home like the other two.
    recentlyAdded: List<Track> = emptyList(),
    mostPlayed: List<Track> = emptyList(),
    onPlayFrom: (List<Track>, Int) -> Unit = { _, _ -> },
    onSeeRecentlyAdded: () -> Unit = {},
    onSeeMostPlayed: () -> Unit = {},
    onMenu: () -> Unit,
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onLibrary: () -> Unit,
    onFolders: () -> Unit,
    onPlaylists: () -> Unit = {},
    onGenres: () -> Unit = {},
    onScan: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onPlayTrack: (Int) -> Unit
) {
    val c = AuroraTheme.colors
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 16.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth().height(64.dp), verticalAlignment = Alignment.CenterVertically) {
                IconCircle(Icons.Rounded.Menu, onClick = onMenu)
                Spacer(Modifier.weight(1f))
                IconCircle(Icons.Rounded.Search, onClick = onSearch)
                IconCircle(Icons.Rounded.MoreVert, onClick = onSettings)
            }
        }
        item { GreetingCard(greetingWords()) }
        item { Spacer(Modifier.height(14.dp)) }
        item {
            GradientCard(
                modifier = Modifier.fillMaxWidth().height(92.dp),
                start = c.bannerStart,
                end = c.bannerEnd,
                radius = 22.dp,
                onClick = onLibrary
            ) {
                // His crop's card is genuinely dark, not frosted like the tiles, but it is
                // not a flat block either: a warm pink and orange glow bleeds in from its
                // left edge. Same material, lit from the corner.
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.linearGradient(
                            colors = listOf(Color(0x55FF9AC1), Color(0x22FFC08A), Color.Transparent),
                            start = androidx.compose.ui.geometry.Offset.Zero,
                            end = androidx.compose.ui.geometry.Offset(620f, 380f),
                        )
                    )
                )
                Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(52.dp).clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF2E9BFF), Color(0xFF3ED2FF)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.your_music), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text(
                            pluralStringResource(R.plurals.song_count_plain, state.tracks.size, state.tracks.size),
                            color = Color.White.copy(alpha = 0.85f),
                            // "3 songs", not "songs 3", when the phone runs right to left.
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDirection = androidx.compose.ui.text.style.TextDirection.Content,
                            ),
                        )
                    }
                    IconCircle(Icons.Rounded.ChevronRight, tint = Color.White, size = 36.dp, mirrorInRtl = true)
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
        item { SectionHeader(stringResource(R.string.quick_access)) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                QuickTile(SevenIcons.Artists, stringResource(R.string.artists), onLibrary, Modifier.weight(1f), tint = Color(0xFF267FFE))
                QuickTile(SevenIcons.Albums, stringResource(R.string.albums), onLibrary, Modifier.weight(1f), tint = Color(0xFF8C71FC))
                // Playlists is his call, not the crop's. The mockup pass quietly traded this
                // tile for Genres; he wants Playlists back on Quick Access, and Genres still
                // lives where it now is, in the Library tabs.
                QuickTile(SevenIcons.Playlists, stringResource(R.string.playlists), onPlaylists, Modifier.weight(1f), tint = Color(0xFF2FA85A))
                QuickTile(SevenIcons.Folders, stringResource(R.string.folders), onFolders, Modifier.weight(1f), tint = Color(0xFF1A2A6C))
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
        item { SectionHeader(stringResource(R.string.recently_played), action = stringResource(R.string.see_all), onAction = onLibrary) }
        if (recent.isEmpty()) {
            item {
                if (state.permissionDenied) {
                    EmptyState(
                        title = stringResource(R.string.no_access_to_your_music),
                        subtitle = stringResource(R.string.android_is_blocking_audio_access_allow_i),
                        action = stringResource(R.string.open_settings),
                        onAction = onOpenSettings,
                        icon = com.seven.play7.ui.theme.SevenIcons.Permissions
                    )
                } else {
                    EmptyState(
                        title = stringResource(R.string.no_music_yet),
                        subtitle = stringResource(R.string.grant_access_to_your_audio_files_and_sev),
                        action = stringResource(R.string.scan_now),
                        onAction = onScan
                    )
                }
            }
        } else {
            items(recent, key = { "recent-${it.id}" }) { track ->
                SongRow(
                    title = track.title,
                    artist = track.displayArtist,
                    artwork = track.artworkUri,
                    trailingText = formatDuration(track.durationMs),
                    onClick = { onPlayTrack(recent.indexOf(track)) },
                    artistFirst = true,
                    container = true,
                )
            }
        }
        if (recentlyAdded.isNotEmpty()) {
            item { Spacer(Modifier.height(14.dp)) }
            item { SectionHeader(stringResource(R.string.recently_added), action = stringResource(R.string.see_all), onAction = onSeeRecentlyAdded) }
            items(recentlyAdded.size, key = { "added-$it" }) { index ->
                val track = recentlyAdded[index]
                SongRow(
                    title = track.title,
                    artist = track.displayArtist,
                    artwork = track.artworkUri,
                    trailingText = formatDuration(track.durationMs),
                    onClick = { onPlayFrom(recentlyAdded, index) },
                    artistFirst = true,
                    container = true,
                )
            }
        }
        if (mostPlayed.isNotEmpty()) {
            item { Spacer(Modifier.height(14.dp)) }
            item { SectionHeader(stringResource(R.string.most_played), action = stringResource(R.string.see_all), onAction = onSeeMostPlayed) }
            items(mostPlayed.size, key = { "played-$it" }) { index ->
                val track = mostPlayed[index]
                SongRow(
                    title = track.title,
                    artist = track.displayArtist,
                    artwork = track.artworkUri,
                    trailingText = formatDuration(track.durationMs),
                    onClick = { onPlayFrom(mostPlayed, index) },
                    artistFirst = true,
                    container = true,
                )
            }
        }
    }
}

/**
 * The greeting, on its own so a frame can render it at any width, font scale and
 * direction.
 *
 * The instructions file lists Home as "time-based greeting with wave emoji; subtitle; sky
 * artwork", and its crop puts the words straight on the sky with no card and no wave, so
 * that is what this draws.
 *
 * The words are capped to the width left after the emoji, measured from the layout. A
 * weight-only cap let a long greeting in a right-to-left layout be measured without a
 * limit and run off the edge of the screen; a measured cap cannot.
 */
@Composable
internal fun GreetingCard(wordsRes: Int) {
    val c = AuroraTheme.colors
    BoxWithConstraints(Modifier.fillMaxWidth().height(250.dp)) {
        val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
        val inner = (maxWidth - 16.dp).coerceAtLeast(0.dp)
        val wordsMax = (inner - (60 * fontScale).dp - 6.dp).coerceAtLeast(0.dp)
        Column(Modifier.align(Alignment.BottomStart).padding(8.dp).fillMaxWidth()) {
            // The words and the emoji are separate text. Inside one string the emoji's
            // glyph is wider than its advance and drew over the last letter ("Good Night"
            // + moon) on a narrow phone. Two boxes cannot overlap, at any width or font
            // scale.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(wordsRes),
                    color = c.textPrimary,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = wordsMax)
                )
                Box(Modifier.width(6.dp))
                Text(
                    stringResource(greetingEmoji()),
                    style = MaterialTheme.typography.displayMedium,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Clip
                )
            }
            Text(
                stringResource(R.string.let_s_play_something_great),
                color = c.textSecondary,
                // An English sentence in a right-to-left layout keeps its own direction,
                // so the "!" stays at the end instead of jumping to the front.
                style = MaterialTheme.typography.titleMedium.copy(
                    textDirection = androidx.compose.ui.text.style.TextDirection.Content,
                ),
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
    }
}

private fun greetingWords(): Int {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> R.string.greeting_morning
        in 12..16 -> R.string.greeting_afternoon
        in 17..21 -> R.string.greeting_evening
        else -> R.string.greeting_night
    }
}

/** The wave, as the mockup shows it, as its own text so it cannot touch the words. */
private fun greetingEmoji(): Int = R.string.greeting_wave
