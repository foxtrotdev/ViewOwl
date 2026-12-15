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
    fun `aligned edges have no line because there is no gap`() {
        val first = IntRect(10, 10, 210, 110)
        val second = IntRect(10, 10, 210, 110)

        assertTrue(measurementLines(first, second).isEmpty())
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
    fun `elements apart on both axes get horizontal and vertical components`() {
        val icon = IntRect(700, 690, 780, 780)
        val file = IntRect(128, 795, 458, 1200)

        val lines = measurementLines(icon, file)

        assertEquals(2, lines.size)
        assertEquals(MeasurementLine(MeasurementSide.RIGHT, 458, 795, 700, 795), lines[0])
        assertEquals(242, lines[0].distancePx)
        assertEquals(MeasurementLine(MeasurementSide.TOP, 700, 795, 700, 780), lines[1])
        assertEquals(15, lines[1].distancePx)
    }

    @Test
    fun `empty rectangles have no lines`() {
        assertTrue(measurementLines(IntRect.EMPTY, IntRect(0, 0, 10, 10)).isEmpty())
        assertTrue(measurementLines(IntRect(0, 0, 10, 10), IntRect.EMPTY).isEmpty())
        assertTrue(measurementLines(IntRect(0, 0, 100, 100), IntRect(10, 10, 20, 20), IntRect.EMPTY).isEmpty())
    }

    @Test
    fun `stacked elements keep the gap and measure remaining sides to the screen`() {
        val container = IntRect(0, 0, 1000, 1000)
        val upper = IntRect(100, 100, 400, 200)
        val lower = IntRect(100, 300, 400, 400)

        val lines = measurementLines(upper, lower, container)

        assertEquals(7, lines.size)
        // Gap between facing edges.
        assertEquals(MeasurementLine(MeasurementSide.TOP, 250, 300, 250, 200), lines.first { it.distancePx == 100 && it.fromY != it.toY })
        // Outer sides of both elements to the container.
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.TOP, 250, 100, 250, 0)))
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.BOTTOM, 250, 400, 250, 1000)))
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.LEFT, 100, 150, 0, 150)))
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.RIGHT, 400, 150, 1000, 150)))
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.LEFT, 100, 350, 0, 350)))
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.RIGHT, 400, 350, 1000, 350)))
        assertFalse(lines.contains(MeasurementLine(MeasurementSide.BOTTOM, 250, 200, 250, 1000)))
        assertFalse(lines.contains(MeasurementLine(MeasurementSide.TOP, 250, 300, 250, 0)))
    }

    @Test
    fun `nested elements measure inner padding and outer margins to the screen`() {
        val container = IntRect(0, 0, 1000, 1000)
        val card = IntRect(100, 100, 900, 900)
        val icon = IntRect(400, 400, 600, 600)

        val lines = measurementLines(card, icon, container)

        assertEquals(8, lines.size)
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.TOP, 500, 400, 500, 100)))
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.BOTTOM, 500, 600, 500, 900)))
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.LEFT, 400, 500, 100, 500)))
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.RIGHT, 600, 500, 900, 500)))
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.TOP, 500, 100, 500, 0)))
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.BOTTOM, 500, 900, 500, 1000)))
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.LEFT, 100, 500, 0, 500)))
        assertTrue(lines.contains(MeasurementLine(MeasurementSide.RIGHT, 900, 500, 1000, 500)))
    }

    @Test
    fun `container selected with a nested item does not duplicate the same lines`() {
        val container = IntRect(0, 0, 1000, 1000)
        val item = IntRect(400, 400, 600, 600)

        val lines = measurementLines(container, item, container)

        assertEquals(4, lines.size)
        assertEquals(setOf(MeasurementSide.TOP, MeasurementSide.BOTTOM, MeasurementSide.LEFT, MeasurementSide.RIGHT), lines.map { it.side }.toSet())
    }

    private fun inside(rect: IntRect, x: Int, y: Int): Boolean =
        x in (rect.left + 1) until rect.right && y in (rect.top + 1) until rect.bottom
}
