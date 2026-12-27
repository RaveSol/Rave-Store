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
        assertTrue(Versions.isNewer("1.0-alpha", "1.0-beta"))
        assertTrue(Versions.isNewer("1.0-beta2", "1.0-rc1"))
        assertFalse(Versions.isNewer("1.0", "1.0-beta"))
        assertFalse(Versions.isNewer("1.0-rc1", "1.0-alpha"))
    }
}
