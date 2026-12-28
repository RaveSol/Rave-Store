package app.ravestore

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WhatsNewTest {
    @Test
    fun firstRunWithFeatureShowsThreeMostRecent() {
        val notes = WhatsNew.forUpdate(lastSeenVersionCode = 0, currentVersionCode = 21)
        assertEquals(listOf(21, 20, 19), notes.map { it.versionCode })
    }

    @Test
    fun updateShowsOnlyNewerVersions() {
        val notes = WhatsNew.forUpdate(lastSeenVersionCode = 20, currentVersionCode = 21)
        assertEquals(listOf(21), notes.map { it.versionCode })
    }

    @Test
    fun alreadySeenShowsNothing() {
        assertTrue(
            WhatsNew.forUpdate(lastSeenVersionCode = 21, currentVersionCode = 21).isEmpty()
        )
    }

    @Test
    fun neverShowsNotesNewerThanInstalled() {
        val notes = WhatsNew.forUpdate(lastSeenVersionCode = 0, currentVersionCode = 19)
        assertEquals(listOf(19), notes.map { it.versionCode })
    }
}
