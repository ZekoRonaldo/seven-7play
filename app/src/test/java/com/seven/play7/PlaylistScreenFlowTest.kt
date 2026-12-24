package com.seven.play7

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import com.seven.play7.data.db.PlaylistEntity
import com.seven.play7.data.db.SevenDatabase
import com.seven.play7.ui.theme.Seven7PlayTheme
import com.seven.play7.ui.viewmodel.PlaylistViewModel
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Zeko reported the playlist he added songs to opening empty and flashing, on
 * debug-31. The screen asks the view model for the playlist's rows on every
 * recomposition; the view model used to build a brand new state flow each time,
 * and a new flow starts at its empty initial value. So every recomposition threw
 * the rows away and reloaded them, which is the flash, and it could settle on the
 * empty state, which is the "No tracks" screen he photographed.
 *
 * These two tests fail on the old view model and pass on the one that keeps one
 * flow per playlist.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class PlaylistScreenFlowTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var db: SevenDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), SevenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() = db.close()

    private suspend fun playlistWithTwoSongs(): Long {
        val dao = db.playlistDao()
        val id = dao.insert(PlaylistEntity(name = "Road Trip"))
        dao.addTrack(id, trackId = 914)
        dao.addTrack(id, trackId = 915)
        return id
    }

    /** Waits until the row count is on screen; a flow emission is not one frame. */
    private fun awaitRows(count: Int) {
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText("rows=$count", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun askingAgainForTheRowsReturnsTheSameFlow() = kotlinx.coroutines.runBlocking {
        val id = playlistWithTwoSongs()
        val vm = PlaylistViewModel(db.playlistDao(), db.favoriteDao())

        // Every recomposition asks again. One flow per playlist means the rows
        // are not thrown away and reloaded; a new flow each time starts empty.
        val first = vm.entries(id)
        val second = vm.entries(id)
        assertSame(first, second)
        assertSame(vm.entries(id), second)
    }

    @Test
    fun theRowsSurviveARecomposition() {
        val vm = PlaylistViewModel(db.playlistDao(), db.favoriteDao())
        val id = kotlinx.coroutines.runBlocking { playlistWithTwoSongs() }

        val tick = mutableIntStateOf(0)
        compose.setContent {
            Seven7PlayTheme {
                // Reading this makes the whole block recompose when it changes,
                // the same way any state change on the screen does.
                val current = tick.intValue
                val rows by vm.entries(id).collectAsStateWithLifecycle()
                Text("rows=${rows.size} tick=$current")
            }
        }

        awaitRows(2)

        repeat(3) {
            compose.runOnUiThread { tick.intValue++ }
            compose.waitForIdle()
            // Old code: the state flow is rebuilt here and the count drops to 0.
            // The flow is asynchronous, so wait for the row count rather than
            // assuming one idle frame is enough: the first frame after a
            // recomposition can still be the initial empty one.
            awaitRows(2)
        }
    }
}
