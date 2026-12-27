package com.seven.play7.nav

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val SEARCH = "search"
    const val LIBRARY = "library"
    // The same screen opened on its Genres tab, which is what Home's Genres tile does.
    const val LIBRARY_GENRES = "library_genres"
    const val MORE = "more"
    const val NOW_PLAYING = "now_playing"
    const val QUEUE = "queue"
    const val PLAYLISTS = "playlists"
    const val PLAYLIST = "playlist/{id}"
    const val SETTINGS = "settings"
    const val APPEARANCE = "appearance"
    // The audio configuration: the equalizer and the effects, one place.
    const val AUDIO = "audio"
    const val EQUALIZER = "equalizer"
    const val EFFECTS = "effects"
    const val SLEEP_TIMER = "sleep_timer"
    const val LYRICS = "lyrics"
    const val AUDIO_INFO = "audio_info/{trackId}"
    const val FOLDERS = "folders"
    const val FOLDER = "folder?path={path}"
    const val ABOUT = "about"
    const val ALBUM = "album/{id}"
    const val ARTIST = "artist?name={name}"
    const val GENRE = "genre?name={name}"
    const val FAVORITES = "favorites"

    fun playlist(id: Long) = "playlist/$id"
    fun audioInfo(trackId: Long) = "audio_info/$trackId"
    fun folder(path: String) = "folder?path=${android.net.Uri.encode(path)}"
    fun album(id: Long) = "album/$id"
    fun artist(name: String) = "artist?name=${android.net.Uri.encode(name)}"
    fun genre(name: String) = "genre?name=${android.net.Uri.encode(name)}"
}

/**
 * Opens the player without stacking a second copy of it, so back from Now Playing
 * always returns to the screen it was opened from.
 */
fun NavHostController.openPlayer() {
    navigate(Routes.NOW_PLAYING) { launchSingleTop = true }
}

/**
 * Switches between the four main tabs without growing the back stack: the tab
 * destinations sit directly above Home, so back from any of them returns Home.
 */
fun NavHostController.toTab(route: String) {
    // Already here: do nothing. Re-navigating would pop and rebuild the screen,
    // which is the white flash you get when you tap Home while on Home.
    if (currentDestination?.route == route) return
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
