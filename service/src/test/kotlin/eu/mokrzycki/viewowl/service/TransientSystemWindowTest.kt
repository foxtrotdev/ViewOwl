package eu.mokrzycki.viewowl.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransientSystemWindowTest {
    @Test
    fun `clipboard overlay and android system windows are ignored`() {
        assertTrue(isTransientSystemWindow("com.android.systemui"))
        assertTrue(isTransientSystemWindow("android"))
    }

    @Test
    fun `target and launcher windows still change the inspected app`() {
        assertFalse(isTransientSystemWindow("com.android.settings"))
        assertFalse(isTransientSystemWindow("com.example.app"))
        assertFalse(isTransientSystemWindow("com.google.android.apps.nexuslauncher"))
    }
}
