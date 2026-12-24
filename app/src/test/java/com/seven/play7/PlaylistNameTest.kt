package com.seven.play7

import com.seven.play7.ui.screens.cleanPlaylistName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** A playlist name has to survive the trip from the dialog to the database. */
class PlaylistNameTest {

    @Test
    fun aTypedNameIsTrimmedAndKept() {
        assertEquals("Chill Vibes", cleanPlaylistName("  Chill Vibes  "))
    }

    @Test
    fun anEmptyNameIsRejected() {
        assertNull(cleanPlaylistName(""))
        assertNull(cleanPlaylistName("   "))
    }

    @Test
    fun namesWithSpacesInsideSurvive() {
        assertEquals("Road Trip 2027", cleanPlaylistName("Road Trip 2027"))
    }
}
