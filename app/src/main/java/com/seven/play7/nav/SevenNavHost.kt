package com.seven.play7.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.seven.play7.ui.screens.AboutScreen
import com.seven.play7.ui.screens.AppearanceScreen
import com.seven.play7.ui.screens.AudioSettingsScreen
import com.seven.play7.ui.screens.AudioEffectsScreen
import com.seven.play7.ui.screens.AudioInfoScreen
import com.seven.play7.ui.screens.EqualizerScreen
import com.seven.play7.ui.screens.FoldersScreen
import com.seven.play7.ui.screens.HomeScreen
import com.seven.play7.ui.screens.LibraryScreen
import com.seven.play7.ui.screens.LyricsScreen
import com.seven.play7.ui.screens.MoreScreen
import com.seven.play7.ui.screens.NowPlayingScreen
import com.seven.play7.ui.screens.PlaylistDetailScreen
import com.seven.play7.ui.screens.PlaylistsScreen
import com.seven.play7.ui.screens.QueueScreen
import com.seven.play7.ui.screens.SearchScreen
import com.seven.play7.ui.screens.SettingsScreen
import com.seven.play7.ui.screens.SleepTimerScreen
import com.seven.play7.ui.screens.SplashScreen
import com.seven.play7.ui.screens.TrackListScreen
import com.seven.play7.nav.openPlayer

@Composable
fun SevenNavHost(modifier: Modifier = Modifier) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.SPLASH, modifier = modifier) {
        composable(Routes.SPLASH) {
            SplashScreen(onDone = {
                nav.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
            })
        }
        composable(Routes.HOME) {
            HomeScreen(nav = nav, onOpenPlayer = { nav.openPlayer() })
        }
        composable(Routes.SEARCH) { SearchScreen(nav = nav, onOpenPlayer = { nav.openPlayer() }) }
        composable(Routes.LIBRARY) { LibraryScreen(nav = nav, onOpenPlayer = { nav.openPlayer() }) }
        composable(Routes.LIBRARY_GENRES) {
            LibraryScreen(
                nav = nav,
                onOpenPlayer = { nav.openPlayer() },
                initialTab = com.seven.play7.ui.screens.LibraryTab.GENRES,
            )
        }
        composable(Routes.MORE) { MoreScreen(nav = nav, onOpenPlayer = { nav.openPlayer() }) }
        composable(Routes.NOW_PLAYING) {
            NowPlayingScreen(nav = nav, onCollapse = { nav.popBackStack() })
        }
        composable(Routes.QUEUE) { QueueScreen(nav = nav) }
        composable(Routes.PLAYLISTS) { PlaylistsScreen(nav = nav) }
        composable(Routes.PLAYLIST, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            PlaylistDetailScreen(nav = nav, playlistId = entry.arguments?.getLong("id") ?: 0L)
        }
        composable(Routes.SETTINGS) { SettingsScreen(nav = nav) }
        composable(Routes.APPEARANCE) { AppearanceScreen(nav = nav) }
        composable(Routes.AUDIO) { AudioSettingsScreen(nav = nav) }
        composable(Routes.EQUALIZER) { EqualizerScreen(nav = nav) }
        composable(Routes.EFFECTS) { AudioEffectsScreen(nav = nav) }
        composable(Routes.SLEEP_TIMER) { SleepTimerScreen(nav = nav) }
        composable(Routes.LYRICS) { LyricsScreen(nav = nav) }
        composable(Routes.AUDIO_INFO, arguments = listOf(navArgument("trackId") { type = NavType.LongType })) { entry ->
            AudioInfoScreen(nav = nav, trackId = entry.arguments?.getLong("trackId") ?: -1L)
        }
        composable(Routes.FOLDERS) { FoldersScreen(nav = nav) }
        composable(Routes.FOLDER, arguments = listOf(navArgument("path") { type = NavType.StringType; defaultValue = "" })) { entry ->
            TrackListScreen(nav = nav, title = entry.arguments?.getString("path")?.substringAfterLast('/') ?: "Folder", folderPath = entry.arguments?.getString("path"))
        }
        composable(Routes.ALBUM, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            TrackListScreen(nav = nav, title = "Album", albumId = entry.arguments?.getLong("id"))
        }
        composable(Routes.ARTIST, arguments = listOf(navArgument("name") { type = NavType.StringType; defaultValue = "" })) { entry ->
            TrackListScreen(nav = nav, title = entry.arguments?.getString("name") ?: "Artist", artistName = entry.arguments?.getString("name"))
        }
        composable(Routes.GENRE, arguments = listOf(navArgument("name") { type = NavType.StringType; defaultValue = "" })) { entry ->
            TrackListScreen(nav = nav, title = entry.arguments?.getString("name") ?: "Genre", genreName = entry.arguments?.getString("name"))
        }
        composable(Routes.FAVORITES) { TrackListScreen(nav = nav, title = "Favorites", favoritesOnly = true) }
        composable(Routes.ABOUT) { AboutScreen(nav = nav) }
    }
}
