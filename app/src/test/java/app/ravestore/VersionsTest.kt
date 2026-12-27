package app.ravestore

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionsTest {
    @Test
    fun comparesNumerically() {
        assertTrue(Versions.isNewer("1.2", "v1.2.1"))
        assertTrue(Versions.isNewer("1.2", "1.20"))
        assertTrue(Versions.isNewer("1.0-beta", "1.0"))
        assertFalse(Versions.isNewer("1.2.3", "1.2.2"))
        assertFalse(Versions.isNewer("1.2.3", "v1.2.3"))
    }
}
