package eu.mokrzycki.viewowl.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MeasurementLinesTest {
    @Test
    fun `draws four lines from the selected item to the container edges`() {
        val container = IntRect(0, 0, 1000, 600)
        val item = IntRect(100, 50, 400, 150)

        val lines = measurementLines(container, item).associateBy { it.side }

        assertEquals(MeasurementLine(MeasurementSide.LEFT, 100, 100, 0, 100), lines[MeasurementSide.LEFT])
        assertEquals(MeasurementLine(MeasurementSide.RIGHT, 400, 100, 1000, 100), lines[MeasurementSide.RIGHT])
        assertEquals(MeasurementLine(MeasurementSide.TOP, 250, 50, 250, 0), lines[MeasurementSide.TOP])
        assertEquals(MeasurementLine(MeasurementSide.BOTTOM, 250, 150, 250, 600), lines[MeasurementSide.BOTTOM])
        assertEquals(
            listOf(100, 600, 50, 450),
            listOf(
                MeasurementSide.LEFT,
                MeasurementSide.RIGHT,
                MeasurementSide.TOP,
                MeasurementSide.BOTTOM,
            ).map { requireNotNull(lines[it]).distancePx },
        )
    }

    @Test
    fun `aligned edges produce zero length lines that callers can skip`() {
        val container = IntRect(10, 10, 210, 110)
        val item = IntRect(10, 10, 210, 110)

        assertTrue(measurementLines(container, item).all { it.distancePx == 0 })
    }

    @Test
    fun `lines stay inside the container when the item overflows it`() {
        val container = IntRect(0, 0, 100, 50)
        val item = IntRect(10, 100, 20, 200)

        val left = requireNotNull(measurementLines(container, item).firstOrNull { it.side == MeasurementSide.LEFT })

        assertEquals(50, left.fromY)
        assertEquals(50, left.toY)
        assertEquals(10, left.distancePx)
    }

    @Test
    fun `empty rectangles have no lines`() {
        assertTrue(measurementLines(IntRect.EMPTY, IntRect(0, 0, 10, 10)).isEmpty())
        assertTrue(measurementLines(IntRect(0, 0, 10, 10), IntRect.EMPTY).isEmpty())
    }
}
