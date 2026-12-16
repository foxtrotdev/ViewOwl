package eu.mokrzycki.viewowl.service.bubble

import org.junit.Assert.assertEquals
import org.junit.Test

class BubbleGeometryTest {

    @Test
    fun usesDefaultsWhenNothingWasSaved() {
        assertEquals(BubblePosition(0, 672), BubbleGeometry.initial(-1, 672, 2000))
    }

    @Test
    fun keepsSavedPosition() {
        assertEquals(BubblePosition(0, 120), BubbleGeometry.initial(120, 672, 2000))
    }

    @Test
    fun clampsInsideTheScreen() {
        assertEquals(BubblePosition(0, 0), BubbleGeometry.initial(-40, 672, 2000))
        assertEquals(BubblePosition(0, 2000), BubbleGeometry.initial(2600, 672, 2000))
        assertEquals(BubblePosition(0, 0), BubbleGeometry.initial(672, 672, -10))
    }

    @Test
    fun dragMovesOnlyVerticallyAndClamps() {
        assertEquals(60, BubbleGeometry.verticalDrag(100, -40.4f, 1000))
        assertEquals(0, BubbleGeometry.verticalDrag(100, -400f, 1000))
        assertEquals(1000, BubbleGeometry.verticalDrag(900, 400f, 1000))
    }
}
