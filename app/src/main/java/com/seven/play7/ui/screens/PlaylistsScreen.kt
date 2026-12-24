package com.seven.play7.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.data.db.PlaylistWithCount
import com.seven.play7.nav.Routes
import com.seven.play7.ui.components.GlassCard
import com.seven.play7.ui.components.IconCircle
import com.seven.play7.ui.components.NavTab
import com.seven.play7.ui.components.SongRow
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.viewmodel.PlaylistViewModel

@Composable
fun PlaylistsScreen(nav: NavHostController) {
    val c = AuroraTheme.colors
    val vm: PlaylistViewModel = hiltViewModel()
    val playlists by vm.playlists.collectAsStateWithLifecycle()
    val favoriteCount by vm.favoriteCount.collectAsStateWithLifecycle()

    AuroraScaffold(nav = nav, selectedTab = NavTab.LIBRARY) {
        PlaylistsContent(
            playlists = playlists,
            favoriteCount = favoriteCount,
            onCreate = { name -> vm.create(name) },
            onOpen = { id -> nav.navigate(Routes.playlist(id)) },
            onDelete = { id -> vm.delete(id) },
            onMore = { nav.navigate(Routes.MORE) },
            onFavorites = { nav.navigate(Routes.FAVORITES) },
        )
    }
}

/** Stateless Playlists body. */
/**
 * A colourful glyph per playlist, so each list has its own picture the way the
 * design shows them. Named playlists get a matching one; anything else gets a
 * stable one from the palette, so a playlist always looks the same.
 */
fun playlistGlyph(name: String): String {
    val n = name.lowercase()
    fun has(vararg keys: String) = keys.any { it in n }
    return when {
        has("chill", "calm", "sleep", "ambient", "lofi", "lo-fi", "chillout") -> "\uD83C\uDF34"
        has("relax", "yoga", "meditat", "zen", "focus") -> "\uD83E\uDEB7"
        has("work", "gym", "fitness", "run", "power", "lift") -> "\uD83C\uDFCB\uD83C\uDFFB"
        has("road", "trip", "drive", "car", "highway") -> "\uD83D\uDE97"
        has("party", "dance", "club", "hits") -> "\uD83C\uDF89"
        has("rock", "metal", "guitar", "punk") -> "\uD83C\uDFB8"
        has("night", "late", "moon", "midnight") -> "\uD83C\uDF19"
        has("love", "heart", "fav") -> "\u2764\uFE0F"
        else -> {
            val palette = listOf(
                "\uD83C\uDFB5", "\uD83C\uDFB6", "\uD83C\uDFA7", "\uD83C\uDFB9",
                "\uD83C\uDFBC", "\uD83C\uDFA4", "\uD83C\uDF0A", "\u2B50",
            )
            palette[(name.hashCode().toLong() and 0x7FFFFFFF).rem(palette.size).toInt()]
        }
    }
}

private fun songCountLabel(count: Int): String =
    if (count == 1) "(1 song)" else "($count songs)"

@Composable
fun PlaylistsContent(
    playlists: List<PlaylistWithCount>,
    favoriteCount: Int,
    onCreate: (String) -> Unit,
    onOpen: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onMore: () -> Unit,
    onFavorites: () -> Unit,
) {
    val c = AuroraTheme.colors
    var showCreate by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf<PlaylistWithCount?>(null) }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Playlists", color = c.textPrimary, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            IconCircle(Icons.Rounded.Add, onClick = { showCreate = true })
            Spacer(Modifier.size(6.dp))
            IconCircle(Icons.Rounded.MoreVert, onClick = onMore)
        }
        Spacer(Modifier.height(4.dp))
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp)) {
            item {
                com.seven.play7.ui.components.GradientButton(
                    text = "New Playlist",
                    icon = Icons.Rounded.Add,
                    height = 56.dp,
                    onClick = { showCreate = true },
                )
                Spacer(Modifier.height(12.dp))
            }
            item {
                PlaylistRowCard(
                    glyph = "\u2764\uFE0F",
                    name = "My Favorites",
                    subtitle = songCountLabel(favoriteCount),
                    onClick = onFavorites,
                    onMenu = null,
                )
            }
            items(playlists, key = { it.id }) { playlist ->
                PlaylistRowCard(
                    glyph = playlistGlyph(playlist.name),
                    name = playlist.name,
                    subtitle = songCountLabel(playlist.songCount),
                    onClick = { onOpen(playlist.id) },
                    onMenu = { confirmDelete = playlist },
                )
            }
        }
    }
    confirmDelete?.let { playlist ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("Delete playlist?") },
            text = { Text("\u201c${playlist.name}\u201d and its list are removed. Your songs stay on the phone.") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    onDelete(playlist.id)
                    confirmDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { confirmDelete = null }) { Text("Cancel") }
            },
        )
    }
    if (showCreate) {
        androidx.compose.material3.AlertDialog(
                onDismissRequest = { showCreate = false },
                title = { Text("New playlist") },
                text = {
                    androidx.compose.foundation.text.BasicTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.textPrimary),
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = {
                        if (newName.isNotBlank()) onCreate(newName)
                        newName = ""
                        showCreate = false
                    }) { Text("Create") }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showCreate = false }) { Text("Cancel") }
                },
            )
    }
}

@Composable
private fun PlaylistRowCard(
    glyph: String,
    name: String,
    subtitle: String,
    onClick: () -> Unit,
    onMenu: (() -> Unit)?,
) {
    val c = AuroraTheme.colors
    GlassCard(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        radius = 20.dp,
        onClick = onClick,
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                Text(glyph, fontSize = 26.sp)
            }
            Spacer(Modifier.size(14.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = c.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                Text(subtitle, color = c.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
            if (onMenu != null) {
                IconCircle(Icons.Rounded.MoreVert, size = 34.dp, onClick = onMenu)
            }
        }
    }
}
