package com.seven.play7.data

import android.net.Uri

/** One audio file discovered through MediaStore. */
data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val uri: Uri,
    val path: String,
    val folder: String,
    val trackNumber: Int,
    val year: Int,
    val mimeType: String,
    val bitrate: Int,
    val sampleRate: Int,
    val sizeBytes: Long,
    val genre: String?,
) {
    val folderName: String get() = folder.substringAfterLast('/').ifBlank { folder }
    val displayArtist: String get() = artist.ifBlank { "Unknown artist" }
    val displayAlbum: String get() = album.ifBlank { "Unknown album" }
    val artworkUri: Uri get() = Uri.parse("content://media/external/audio/albumart/$albumId")
}

data class Album(val id: Long, val name: String, val artist: String, val trackCount: Int, val artworkUri: Uri?)
data class Artist(val name: String, val trackCount: Int, val albumCount: Int, val artworkUri: Uri?)
data class Genre(val name: String, val trackCount: Int)
data class Folder(val path: String, val name: String, val trackCount: Int)

enum class SortOrder(val label: String) {
    TITLE_ASC("Title A-Z"),
    TITLE_DESC("Title Z-A"),
    ARTIST_ASC("Artist A-Z"),
    ALBUM_ASC("Album A-Z"),
    DATE_ADDED("Recently added"),
    DURATION("Duration"),
    MOST_PLAYED("Most played"),
}
