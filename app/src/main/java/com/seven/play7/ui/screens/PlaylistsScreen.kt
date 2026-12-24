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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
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

    AuroraScaffold(nav = nav, selectedTab = NavTab.LIBRARY) {
        PlaylistsContent(
            playlists = playlists,
            onCreate = { name -> vm.create(name) },
            onOpen = { id -> nav.navigate(Routes.playlist(id)) },
            onDelete = { id -> vm.delete(id) },
            onMore = { nav.navigate(Routes.MORE) },
            onFavorites = { nav.navigate(Routes.FAVORITES) },
        )
    }
}

/** Stateless Playlists body. */
@Composable
fun PlaylistsContent(
    playlists: List<com.seven.play7.data.db.PlaylistEntity>,
    onCreate: (String) -> Unit,
    onOpen: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onMore: () -> Unit,
    onFavorites: () -> Unit,
) {
    val c = AuroraTheme.colors
    var showCreate by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            IconCircle(Icons.Rounded.Add, onClick = { showCreate = true })
            Spacer(Modifier.size(6.dp))
            Text("Playlists", color = c.textPrimary, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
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
            items(playlists, key = { it.id }) { playlist ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    radius = 20.dp,
                    onClick = { onOpen(playlist.id) },
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PlaylistPlay, null, tint = c.accent, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.size(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(playlist.name, color = c.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                            Text("Tap to open", color = c.textSecondary, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconCircle(Icons.Rounded.MoreVert, size = 34.dp, onClick = { onDelete(playlist.id) })
                    }
                }
            }
            item {
                Spacer(Modifier.height(10.dp))
                GlassCard(Modifier.fillMaxWidth(), radius = 20.dp, onClick = onFavorites) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Favorite, null, tint = Color(0xFFFF3B6B), modifier = Modifier.size(28.dp))
                        Spacer(Modifier.size(14.dp))
                        Text("My Favorites", color = c.textPrimary, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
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
