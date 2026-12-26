package com.seven.play7.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Reads the device's audio through MediaStore. */
@Singleton
class MediaLibraryRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val _tracks = MutableStateFlow<List<Track>>(emptyList())
    val tracks: StateFlow<List<Track>> = _tracks.asStateFlow()

    private val _scanning = MutableStateFlow(false)
    val scanning: StateFlow<Boolean> = _scanning.asStateFlow()

    /** Every folder on the device, including the ones the user has excluded. */
    private val _allFolders = MutableStateFlow<List<Folder>>(emptyList())
    val allFolders: StateFlow<List<Folder>> = _allFolders.asStateFlow()

    private val _permissionDenied = MutableStateFlow(false)
    val permissionDenied: StateFlow<Boolean> = _permissionDenied.asStateFlow()

    private val scope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + Dispatchers.IO,
    )
    private var lastIgnoreShortClips = true
    private var lastIgnoredFolders: Set<String> = emptySet()
    private var lastIncludedFolders: Set<String> = emptySet()

    init {
        // Live updates: when a file is added or removed the list refreshes itself
        // instead of waiting for a manual rescan.
        val observer = object : android.database.ContentObserver(android.os.Handler(android.os.Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                scope.launch {
                    runCatching { scan(lastIgnoreShortClips, lastIgnoredFolders, lastIncludedFolders) }
                }
            }
        }
        runCatching {
            context.contentResolver.registerContentObserver(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                true,
                observer,
            )
        }
    }

    suspend fun scan(
        ignoreShortClips: Boolean,
        ignoredFolders: Set<String>,
        // Folders he picked in the system picker, as filesystem paths. Empty means every
        // folder on the phone, which is what a fresh install should do.
        includedFolders: Set<String> = emptySet(),
    ) = withContext(Dispatchers.IO) {
        lastIgnoreShortClips = ignoreShortClips
        lastIgnoredFolders = ignoredFolders
        lastIncludedFolders = includedFolders
        _scanning.value = true
        try {
            val raw = queryMediaStore()
            _allFolders.value = raw.toFolders()
            val found = raw.filterTracks(ignoreShortClips, ignoredFolders, includedFolders)
            _tracks.value = found.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
            _permissionDenied.value = false
        } finally {
            _scanning.value = false
        }
    }

    fun markPermissionDenied() {
        _permissionDenied.value = true
        _tracks.value = emptyList()
    }

    private fun queryMediaStore(): List<Track> {
        val collection: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.YEAR,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.BITRATE,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.GENRE,
            MediaStore.Audio.Media.DATE_MODIFIED,
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val out = ArrayList<Track>(512)
        context.contentResolver.query(collection, projection, selection, null, null)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val trackCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            val yearCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val bitrateCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.BITRATE)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val genreCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.GENRE)
            val modifiedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val path = cursor.getString(dataCol) ?: ""
                val displayName = cursor.getString(nameCol) ?: ""
                val title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() }
                    ?: displayName.substringBeforeLast('.').ifBlank { "Unknown track" }
                out += Track(
                    id = id,
                    title = title,
                    artist = cursor.getString(artistCol).orEmpty(),
                    album = cursor.getString(albumCol).orEmpty(),
                    albumId = cursor.getLong(albumIdCol),
                    durationMs = cursor.getLong(durationCol),
                    uri = ContentUris.withAppendedId(collection, id),
                    path = path,
                    folder = path.substringBeforeLast('/', ""),
                    trackNumber = cursor.getInt(trackCol),
                    year = cursor.getInt(yearCol),
                    mimeType = cursor.getString(mimeCol).orEmpty(),
                    bitrate = cursor.getInt(bitrateCol),
                    sampleRate = 0,
                    sizeBytes = cursor.getLong(sizeCol),
                    genre = cursor.getString(genreCol),
                    dateModified = cursor.getLong(modifiedCol),
                )
            }
        }
        return out
    }

    companion object {
        const val MIN_CLIP_MS = 30_000L
    }
}

/**
 * The scanning rules: short clips, folders he excluded, and the folders he picked, applied the
 * same way everywhere.
 *
 * [includedFolders] is the folder picker's answer. When it is empty the whole phone is scanned,
 * so nothing has to be chosen before the app finds music; when it is not, a track has to live
 * in one of those folders or under one of them.
 */
fun List<Track>.filterTracks(
    ignoreShortClips: Boolean,
    ignoredFolders: Set<String>,
    includedFolders: Set<String> = emptySet(),
): List<Track> =
    filter { !ignoreShortClips || it.durationMs >= MediaLibraryRepository.MIN_CLIP_MS }
        .filter { track -> ignoredFolders.none { track.folder == it || track.folder.startsWith("$it/") } }
        .filter { track ->
            includedFolders.isEmpty() ||
                includedFolders.any { track.folder == it || track.folder.startsWith("$it/") }
        }

/**
 * The filesystem path behind a folder chosen with the system picker.
 *
 * The picker hands back a document tree such as content://…/tree/primary%3AMusic%2FAlbums, whose
 * document id names the volume and the path inside it. That is what lets the MediaStore scan,
 * which already knows every file's real folder, honour a folder he picked without a second
 * scanning pipeline.
 */
fun scanFolderPath(uri: android.net.Uri): String? {
    if (uri.scheme.isNullOrBlank()) return uri.path
    val docId = runCatching { android.provider.DocumentsContract.getTreeDocumentId(uri) }.getOrNull()
        ?: return null
    val volume = docId.substringBefore(':', "")
    val inside = docId.substringAfter(':', "")
    val root = when {
        volume.equals("primary", true) -> android.os.Environment.getExternalStorageDirectory().absolutePath
        volume.isBlank() -> return null
        else -> "/storage/$volume"
    }
    return if (inside.isBlank()) root else "$root/$inside"
}

fun List<Track>.toAlbums(): List<Album> = groupBy { it.albumId }
    .map { (id, list) ->
        Album(
            id = id,
            name = list.first().displayAlbum,
            artist = list.first().displayArtist,
            trackCount = list.size,
            artworkUri = list.first().artworkUri,
        )
    }
    .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })

fun List<Track>.toArtists(): List<Artist> = groupBy { it.displayArtist }
    .map { (name, list) ->
        Artist(
            name = name,
            trackCount = list.size,
            albumCount = list.map { it.albumId }.distinct().size,
            artworkUri = list.first().artworkUri,
        )
    }
    .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })

fun List<Track>.toGenres(): List<Genre> = groupBy { it.genre?.ifBlank { null } ?: "Unknown genre" }
    .map { (name, list) -> Genre(name, list.size) }
    .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })

fun List<Track>.toFolders(): List<Folder> = groupBy { it.folder }
    .map { (path, list) -> Folder(path, path.substringAfterLast('/').ifBlank { path }, list.size) }
    .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })

fun List<Track>.sortedBy(order: SortOrder, playCounts: Map<Long, Int> = emptyMap()): List<Track> = when (order) {
    SortOrder.TITLE_ASC -> sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
    SortOrder.TITLE_DESC -> sortedWith(compareByDescending(String.CASE_INSENSITIVE_ORDER) { it.title })
    SortOrder.ARTIST_ASC -> sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.displayArtist })
    SortOrder.ALBUM_ASC -> sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.displayAlbum })
    SortOrder.DATE_ADDED -> sortedByDescending { it.id }
    SortOrder.DURATION -> sortedByDescending { it.durationMs }
    SortOrder.MOST_PLAYED -> sortedWith(
        compareByDescending<Track> { playCounts[it.id] ?: 0 }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title },
    )
}

fun List<Track>.search(query: String): List<Track> {
    if (query.isBlank()) return this
    val q = query.trim()
    return filter {
        it.title.contains(q, true) || it.displayArtist.contains(q, true) || it.displayAlbum.contains(q, true)
    }
}

fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

fun formatSize(bytes: Long): String = when {
    bytes >= 1_048_576 -> "%.1f MB".format(bytes / 1_048_576.0)
    bytes >= 1024 -> "%.0f KB".format(bytes / 1024.0)
    else -> "$bytes B"
}

fun formatSampleRate(hz: Int): String = if (hz > 0) "%.1f kHz".format(hz / 1000.0) else "Unknown"
