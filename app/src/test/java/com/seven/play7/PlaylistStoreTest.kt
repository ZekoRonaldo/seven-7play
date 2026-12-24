package com.seven.play7

import androidx.room.Room
import com.seven.play7.data.db.PlaylistEntity
import com.seven.play7.data.db.SevenDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The playlist path end to end at the storage layer: what a create, rename, add
 * and delete actually do to the database, and whether the list the screen reads
 * reflects them. Zeko reported that playlist actions did nothing on the phone;
 * these fail if the write never lands or the list never updates.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlaylistStoreTest {

    private lateinit var db: SevenDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), SevenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun creatingAPlaylistPutsItInTheListTheScreenReads() = runTest {
        val dao = db.playlistDao()
        assertTrue(dao.observeAllWithCounts().first().isEmpty())

        val id = dao.insert(PlaylistEntity(name = "Chill Vibes"))

        val rows = dao.observeAllWithCounts().first()
        assertEquals(1, rows.size)
        assertEquals("Chill Vibes", rows.single().name)
        assertEquals(0, rows.single().songCount)
        assertEquals(id, rows.single().id)
    }

    @Test
    fun addingATrackRaisesTheCountAndRenamingChangesTheName() = runTest {
        val dao = db.playlistDao()
        val id = dao.insert(PlaylistEntity(name = "Workout"))

        dao.addTrack(id, trackId = 42)
        dao.addTrack(id, trackId = 43)
        assertEquals(2, dao.observeAllWithCounts().first().single().songCount)

        dao.rename(id, "Gym")
        val row = dao.observeAllWithCounts().first().single()
        assertEquals("Gym", row.name)
        assertEquals(2, row.songCount)
        assertEquals(listOf(42L, 43L), dao.observeTrackIds(id).first())
    }

    @Test
    fun deletingAPlaylistRemovesItAndItsTracks() = runTest {
        val dao = db.playlistDao()
        val id = dao.insert(PlaylistEntity(name = "Road Trip"))
        dao.addTrack(id, trackId = 7)

        // The path the screen uses: the playlist and its rows go together.
        dao.deleteWithTracks(id)

        assertTrue(dao.observeAllWithCounts().first().isEmpty())
        assertTrue(dao.observeTrackIds(id).first().isEmpty())
    }

    @Test
    fun reorderingAPlaylistKeepsEveryRowAndTheNewOrder() = runTest {
        val dao = db.playlistDao()
        val id = dao.insert(PlaylistEntity(name = "Shuffle"))

        dao.addTrack(id, trackId = 7)
        dao.addTrack(id, trackId = 8)
        dao.addTrack(id, trackId = 7) // the same song twice is allowed

        // Drag the last row to the top.
        dao.replaceOrder(id, listOf(7L, 7L, 8L))

        val entries = dao.observeEntries(id).first()
        assertEquals(listOf(0, 1, 2), entries.map { it.position })
        assertEquals(listOf(7L, 7L, 8L), entries.map { it.trackId })
        assertEquals(3, dao.observeAllWithCounts().first().single().songCount)
    }

    @Test
    fun favoritesCountIsWhatThePlaylistsScreenShows() = runTest {
        val favorites = db.favoriteDao()
        assertEquals(0, favorites.observeCount().first())
        favorites.add(com.seven.play7.data.db.FavoriteEntity(trackId = 1))
        favorites.add(com.seven.play7.data.db.FavoriteEntity(trackId = 2))
        assertEquals(2, favorites.observeCount().first())
    }
}
