package com.seven.play7.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
)

/** One row of a playlist. The same song can sit at two positions, so position is its identity. */
data class PlaylistEntry(
    val position: Int,
    val trackId: Long,
)

/** A playlist with the number of songs in it, for the list on the Playlists screen. */
data class PlaylistWithCount(
    val id: Long,
    val name: String,
    val songCount: Int,
)

@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "position"],
    indices = [Index("trackId")],
)
data class PlaylistTrackEntity(
    val playlistId: Long,
    val trackId: Long,
    val position: Int,
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val trackId: Long,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey val trackId: Long,
    val lastPlayedAt: Long,
    val playCount: Int,
)
