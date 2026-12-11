package eu.mokrzycki.viewowl.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntRectTest {
    @Test
    fun `computes size and center`() {
        val rect = IntRect(10, 20, 110, 220)

        assertEquals(100, rect.width)
        assertEquals(200, rect.height)
        assertEquals(20000, rect.area)
        assertEquals(60, rect.centerX)
        assertEquals(120, rect.centerY)
    }

    @Test
    fun `intersection and containment`() {
        val a = IntRect(0, 0, 100, 100)
        val b = IntRect(50, 50, 150, 150)

        assertTrue(a.intersects(b))
        assertEquals(2500, a.intersectionArea(b))
        assertTrue(a.contains(0, 0))
        assertFalse(a.contains(100, 100))
        assertTrue(IntRect(0, 0, 200, 200).contains(a))
    }

    @Test
    fun `empty rect contains nothing`() {
        val empty = IntRect(10, 10, 10, 10)

        assertTrue(empty.isEmpty)
        assertFalse(empty.contains(10, 10))
        assertEquals(0, empty.area)
    }
}
