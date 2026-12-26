package com.seven.play7.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<PlaylistEntity>>

    @Query(
        """SELECT p.id AS id, p.name AS name, COUNT(pt.trackId) AS songCount
           FROM playlists p LEFT JOIN playlist_tracks pt ON pt.playlistId = p.id
           GROUP BY p.id, p.name ORDER BY p.createdAt ASC"""
    )
    fun observeAllWithCounts(): Flow<List<PlaylistWithCount>>

    @Query("SELECT * FROM playlists WHERE id = :id")
    suspend fun byId(id: Long): PlaylistEntity?

    @Query("SELECT COUNT(*) FROM playlist_tracks WHERE playlistId = :id")
    fun observeCount(id: Long): Flow<Int>

    @Query("SELECT trackId FROM playlist_tracks WHERE playlistId = :id ORDER BY position ASC")
    fun observeTrackIds(id: Long): Flow<List<Long>>

    @Query("SELECT position, trackId FROM playlist_tracks WHERE playlistId = :id ORDER BY position ASC")
    fun observeEntries(id: Long): Flow<List<PlaylistEntry>>

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND position = :position")
    suspend fun deleteEntry(playlistId: Long, position: Int)

    @Insert
    suspend fun insert(playlist: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun delete(id: Long)

    /** Deleting a playlist must not leave its rows behind in playlist_tracks. */
    @Transaction
    suspend fun deleteWithTracks(id: Long) {
        clearTracks(id)
        delete(id)
    }

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :id")
    suspend fun clearTracks(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracks(rows: List<PlaylistTrackEntity>)

    @Query("SELECT COALESCE(MAX(position), -1) FROM playlist_tracks WHERE playlistId = :id")
    suspend fun maxPosition(id: Long): Int

    @Transaction
    suspend fun addTrack(playlistId: Long, trackId: Long) {
        val next = maxPosition(playlistId) + 1
        insertTracks(listOf(PlaylistTrackEntity(playlistId, trackId, next)))
    }

    /** Adds a whole selection, keeping the order he sees in the list. */
    @Transaction
    suspend fun addTracks(playlistId: Long, trackIds: List<Long>) {
        if (trackIds.isEmpty()) return
        val first = maxPosition(playlistId) + 1
        insertTracks(trackIds.mapIndexed { index, id -> PlaylistTrackEntity(playlistId, id, first + index) })
    }

    @Transaction
    suspend fun replaceOrder(playlistId: Long, orderedTrackIds: List<Long>) {
        clearTracks(playlistId)
        insertTracks(orderedTrackIds.mapIndexed { index, id -> PlaylistTrackEntity(playlistId, id, index) })
    }

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun removeTrack(playlistId: Long, trackId: Long)
}

@Dao
interface FavoriteDao {
    @Query("SELECT trackId FROM favorites ORDER BY addedAt DESC")
    fun observeIds(): Flow<List<Long>>

    @Query("SELECT COUNT(*) FROM favorites")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE trackId = :trackId")
    suspend fun remove(trackId: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE trackId = :trackId)")
    suspend fun isFavorite(trackId: Long): Boolean
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history ORDER BY lastPlayedAt DESC")
    fun observeAll(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history ORDER BY playCount DESC")
    fun observeMostPlayed(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: HistoryEntity)

    @Query("SELECT * FROM history WHERE trackId = :trackId")
    suspend fun byTrack(trackId: Long): HistoryEntity?

    @Query("SELECT COUNT(*) FROM history")
    suspend fun count(): Int
}
