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
    // When the file was last written, as MediaStore reports it. The waveform cache is keyed on
    // it together with the size, so a file he replaces at the same path gets a fresh waveform
    // instead of the old one.
    val dateModified: Long = 0L,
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

enum class SortOrder(@androidx.annotation.StringRes val labelRes: Int) {
    TITLE_ASC(com.seven.play7.R.string.sort_title_asc),
    TITLE_DESC(com.seven.play7.R.string.sort_title_desc),
    ARTIST_ASC(com.seven.play7.R.string.sort_artist_asc),
    ALBUM_ASC(com.seven.play7.R.string.sort_album_asc),
    DATE_ADDED(com.seven.play7.R.string.sort_date_added),
    DURATION(com.seven.play7.R.string.sort_duration),
    MOST_PLAYED(com.seven.play7.R.string.sort_most_played),
}
