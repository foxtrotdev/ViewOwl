package eu.mokrzycki.viewowl.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionTest {

    @Test
    fun parsesTagsWithAndWithoutPrefix() {
        assertEquals(AppVersion(1, 2, 0), AppVersion.parse("1.2.0"))
        assertEquals(AppVersion(1, 2, 0), AppVersion.parse("v1.2.0"))
        assertEquals(AppVersion(2, 0, 0), AppVersion.parse("v2.0"))
        assertEquals(AppVersion(1, 3, 0, "beta.1"), AppVersion.parse("v1.3.0-beta.1"))
    }

    @Test
    fun rejectsGarbage() {
        assertNull(AppVersion.parse(""))
        assertNull(AppVersion.parse("latest"))
        assertNull(AppVersion.parse("v1.x.0"))
        assertNull(AppVersion.parse("1.2.3.4"))
    }

    @Test
    fun comparesNumericParts() {
        assertTrue(AppVersion(1, 3, 0) > AppVersion(1, 2, 9))
        assertTrue(AppVersion(2, 0, 0) > AppVersion(1, 99, 99))
        assertFalse(AppVersion(1, 2, 0) > AppVersion(1, 2, 0))
    }

    @Test
    fun releaseIsNewerThanPrerelease() {
        assertTrue(AppVersion(1, 3, 0) > AppVersion(1, 3, 0, "beta.1"))
        assertTrue(AppVersion(1, 3, 0, "beta.1") < AppVersion(1, 3, 0))
    }

    @Test
    fun roundTripsToString() {
        assertEquals("1.2.0", AppVersion(1, 2, 0).toString())
        assertEquals("1.3.0-beta.1", AppVersion(1, 3, 0, "beta.1").toString())
    }
}
