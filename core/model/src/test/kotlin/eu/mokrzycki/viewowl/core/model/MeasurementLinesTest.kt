package eu.mokrzycki.viewowl.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MeasurementLinesTest {
    @Test
    fun `nested elements get the padding on all four sides`() {
        val container = IntRect(0, 0, 1000, 600)
        val item = IntRect(100, 50, 400, 150)

        val lines = measurementLines(container, item).associateBy { it.side }

        assertEquals(MeasurementLine(MeasurementSide.TOP, 250, 50, 250, 0), lines[MeasurementSide.TOP])
        assertEquals(MeasurementLine(MeasurementSide.BOTTOM, 250, 150, 250, 600), lines[MeasurementSide.BOTTOM])
        assertEquals(MeasurementLine(MeasurementSide.LEFT, 100, 100, 0, 100), lines[MeasurementSide.LEFT])
        assertEquals(MeasurementLine(MeasurementSide.RIGHT, 400, 100, 1000, 100), lines[MeasurementSide.RIGHT])
    }

    @Test
    fun `stacked elements get one line in the gap`() {
        val upper = IntRect(0, 0, 200, 40)
        val lower = IntRect(0, 60, 200, 100)

        val lines = measurementLines(upper, lower)

        assertEquals(listOf(MeasurementLine(MeasurementSide.TOP, 100, 60, 100, 40)), lines)
        assertEquals(20, lines.single().distancePx)
    }

    @Test
    fun `side by side elements get one line between facing edges`() {
        val left = IntRect(0, 0, 40, 200)
        val right = IntRect(60, 0, 100, 200)

        val lines = measurementLines(left, right)

        assertEquals(listOf(MeasurementLine(MeasurementSide.LEFT, 60, 100, 40, 100)), lines)
        assertEquals(20, lines.single().distancePx)
    }

    @Test
    fun `partial overlap on the other axis still measures the gap`() {
        val date = IntRect(90, 1090, 280, 1140)
        val meta = IntRect(200, 1310, 700, 1360)

        val lines = measurementLines(date, meta)

        assertEquals(listOf(MeasurementLine(MeasurementSide.TOP, 240, 1310, 240, 1140)), lines)
        assertEquals(170, lines.single().distancePx)
    }

    @Test
    fun `intersecting elements have no free space to measure`() {
        val upper = IntRect(0, 0, 100, 60)
        val lower = IntRect(0, 40, 100, 100)

        assertTrue(measurementLines(upper, lower).isEmpty())
    }

    @Test
    fun `aligned edges keep zero length lines with the value`() {
        val first = IntRect(10, 10, 210, 110)
        val second = IntRect(10, 10, 210, 110)

        val lines = measurementLines(first, second)

        assertEquals(4, lines.size)
        assertTrue(lines.all { it.distancePx == 0 })
    }

    @Test
    fun `lines in a gap stay outside both elements`() {
        val pairs = listOf(
            IntRect(0, 0, 200, 40) to IntRect(0, 60, 200, 100),
            IntRect(0, 0, 40, 200) to IntRect(60, 0, 100, 200),
        )
        for ((first, second) in pairs) {
            for (line in measurementLines(first, second)) {
                val midX = (line.fromX + line.toX) / 2
                val midY = (line.fromY + line.toY) / 2
                assertFalse(inside(first, midX, midY))
                assertFalse(inside(second, midX, midY))
            }
        }
    }

    @Test
    fun `empty rectangles have no lines`() {
        assertTrue(measurementLines(IntRect.EMPTY, IntRect(0, 0, 10, 10)).isEmpty())
        assertTrue(measurementLines(IntRect(0, 0, 10, 10), IntRect.EMPTY).isEmpty())
    }

    private fun inside(rect: IntRect, x: Int, y: Int): Boolean =
        x in (rect.left + 1) until rect.right && y in (rect.top + 1) until rect.bottom
}
