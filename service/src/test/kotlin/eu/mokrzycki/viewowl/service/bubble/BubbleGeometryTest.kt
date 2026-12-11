package eu.mokrzycki.viewowl.service.bubble

import org.junit.Assert.assertEquals
import org.junit.Test

class BubbleGeometryTest {

    @Test
    fun usesDefaultsWhenNothingWasSaved() {
        assertEquals(BubblePosition(16, 672), BubbleGeometry.initial(0, 0, 16, 672))
    }

    @Test
    fun keepsSavedPosition() {
        assertEquals(BubblePosition(240, 120), BubbleGeometry.initial(240, 120, 16, 672))
    }

    @Test
    fun clampsInsideTheScreen() {
        assertEquals(BubblePosition(0, 0), BubbleGeometry.clamp(BubblePosition(-40, -8), 1000, 2000))
        assertEquals(BubblePosition(1000, 2000), BubbleGeometry.clamp(BubblePosition(1400, 2600), 1000, 2000))
        assertEquals(BubblePosition(500, 900), BubbleGeometry.clamp(BubblePosition(500, 900), 1000, 2000))
    }

    @Test
    fun survivesAScreenSmallerThanTheBubble() {
        assertEquals(BubblePosition(0, 0), BubbleGeometry.clamp(BubblePosition(30, 30), -10, -10))
    }

    @Test
    fun dragAddsOffsetAndClamps() {
        val start = BubblePosition(100, 100)
        assertEquals(BubblePosition(140, 60), BubbleGeometry.drag(start, 40.4f, -40.4f, 1000, 1000))
        assertEquals(BubblePosition(1000, 0), BubbleGeometry.drag(start, 1200f, -400f, 1000, 1000))
    }
}
