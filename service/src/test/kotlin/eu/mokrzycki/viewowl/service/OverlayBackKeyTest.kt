package eu.mokrzycki.viewowl.service

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OverlayBackKeyTest {
    @Test
    fun consumesBackKeyUpAndDismisses() {
        var dismissed = 0

        assertTrue(handleOverlayBackKey(KeyEvent.KEYCODE_BACK, KeyEvent.ACTION_UP) { dismissed++ })
        assertEquals(1, dismissed)
    }

    @Test
    fun consumesBackKeyDownWithoutDismissing() {
        var dismissed = 0

        assertTrue(handleOverlayBackKey(KeyEvent.KEYCODE_BACK, KeyEvent.ACTION_DOWN) { dismissed++ })
        assertEquals(0, dismissed)
    }

    @Test
    fun passesOtherKeys() {
        var dismissed = 0

        assertFalse(handleOverlayBackKey(KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.ACTION_UP) { dismissed++ })
        assertEquals(0, dismissed)
    }
}
