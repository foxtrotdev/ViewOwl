package eu.mokrzycki.viewowl.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ElementGapTest {
    @Test
    fun `converts pixels correctly on low-density and high-density screens`() {
        assertEquals(40f, pixelsToDp(30, 0.75f), 0.001f)
        assertEquals(53.333f, pixelsToDp(140, 2.625f), 0.001f)
        assertEquals(30f, pixelsToDp(30, Float.NaN), 0.001f)
    }

    @Test
    fun `measures between the closest edges regardless of selection order`() {
        val first = IntRect(10, 10, 40, 30)
        val second = IntRect(56, 42, 80, 60)

        assertEquals(ElementGap(40, 30, 56, 42), ElementGap.between(first, second))
        assertEquals(ElementGap(56, 42, 40, 30), ElementGap.between(second, first))
    }

    @Test
    fun `chooses the middle of the shared span when only one axis has a gap`() {
        val first = IntRect(10, 20, 90, 50)
        val second = IntRect(30, 70, 60, 100)
        val gap = requireNotNull(ElementGap.between(first, second))

        assertEquals(ElementGap(45, 50, 45, 70), gap)
        assertEquals(0, gap.horizontalPx)
        assertEquals(20, gap.verticalPx)
    }

    @Test
    fun `touching overlapping and nested rectangles have zero gap`() {
        val first = IntRect(10, 10, 50, 50)
        for (second in listOf(IntRect(50, 10, 80, 30), IntRect(20, 20, 55, 55), IntRect(20, 20, 35, 40))) {
            val gap = requireNotNull(ElementGap.between(first, second))
            assertEquals(0, gap.horizontalPx)
            assertEquals(0, gap.verticalPx)
        }
        assertNull(ElementGap.between(first, IntRect.EMPTY))
    }

    @Test
    fun `edge offsets are relative to the first element`() {
        val first = IntRect(10, 20, 60, 70)
        val second = IntRect(10, 32, 68, 80)
        val offsets = requireNotNull(edgeOffsets(first, second))

        assertEquals(0, offsets.left)
        assertEquals(8, offsets.right)
        assertEquals(12, offsets.top)
        assertEquals(10, offsets.bottom)
        assertTrue(offsets.alignedLeft)
        assertFalse(offsets.alignedRight)
    }

    @Test
    fun `edge offsets report negative values when the second element is above`() {
        val first = IntRect(30, 100, 90, 140)
        val second = IntRect(20, 60, 90, 100)
        val offsets = requireNotNull(edgeOffsets(first, second))

        assertEquals(-10, offsets.left)
        assertEquals(0, offsets.right)
        assertEquals(-40, offsets.top)
        assertEquals(-40, offsets.bottom)
    }

    @Test
    fun `edge offsets need two non empty rectangles`() {
        assertNull(edgeOffsets(IntRect(0, 0, 10, 10), IntRect.EMPTY))
        assertNull(edgeOffsets(IntRect.EMPTY, IntRect(0, 0, 10, 10)))
    }
}
