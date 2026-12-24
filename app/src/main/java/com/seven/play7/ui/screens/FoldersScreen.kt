package com.seven.play7.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MoreVert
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.seven.play7.nav.Routes
import com.seven.play7.ui.components.AuroraBackground
import com.seven.play7.ui.components.AuroraTopBar
import com.seven.play7.ui.components.GlassCard
import com.seven.play7.ui.components.IconCircle
import com.seven.play7.ui.theme.AuroraTheme
import com.seven.play7.ui.theme.Tokens
import com.seven.play7.ui.viewmodel.LibraryViewModel
import com.seven.play7.R

@Composable
fun FoldersScreen(nav: NavHostController) {
    val vm: LibraryViewModel = hiltViewModel()
    val state by vm.state.collectAsStateWithLifecycle()

    FoldersContent(
        folders = state.folders,
        onBack = { nav.popBackStack() },
        onSearch = { nav.navigate(Routes.SEARCH) },
        onOpen = { path -> nav.navigate(Routes.folder(path)) },
    )
}

@Composable
fun FoldersContent(
    folders: List<com.seven.play7.data.Folder>,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onOpen: (String) -> Unit,
) {
    val c = AuroraTheme.colors
    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            AuroraTopBar(
                title = stringResource(R.string.folders),
                onBack = onBack,
                trailing = { IconCircle(Icons.Rounded.Search, onClick = onSearch) },
            )
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp)) {
                items(folders, key = { it.path }) { folder ->
                    Row(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpen(folder.path) }
                            .padding(horizontal = 8.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Folder, null, tint = Tokens.FolderYellow, modifier = Modifier.size(42.dp))
                        Spacer(Modifier.size(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(folder.name, color = c.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                            Text(pluralStringResource(R.plurals.song_count_short, folder.trackCount, folder.trackCount), color = c.textSecondary, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconCircle(Icons.Rounded.MoreVert, size = 34.dp, onClick = { onOpen(folder.path) })
                    }
                }
            }
            GlassCard(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp).height(56.dp),
                radius = 20.dp,
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.FolderOpen, null, tint = c.textPrimary, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.size(12.dp))
                    Text(stringResource(R.string.storage_emulated_0), color = c.textPrimary, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Rounded.ChevronRight, null, tint = c.textTertiary)
                }
            }
        }
    }
}
