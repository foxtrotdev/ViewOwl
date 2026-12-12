package eu.mokrzycki.viewowl.core.model

import kotlin.math.abs

enum class MeasurementSide { LEFT, RIGHT, TOP, BOTTOM }

/**
 * One measuring line between the edges of two elements. A line is always
 * horizontal or vertical, so exactly one axis has length.
 */
data class MeasurementLine(
    val side: MeasurementSide,
    val fromX: Int,
    val fromY: Int,
    val toX: Int,
    val toY: Int,
) {
    val distancePx: Int get() = abs(toX - fromX) + abs(toY - fromY)
}

/**
 * Four lines from the second element to the matching edges of the first one:
 * left, right, top and bottom. Lines run through the middle of the second
 * element so they stay visible even when the elements overlap.
 */
fun measurementLines(first: IntRect, second: IntRect): List<MeasurementLine> {
    if (first.isEmpty || second.isEmpty) return emptyList()
    val y = second.centerY.coerceIn(first.top, first.bottom)
    val x = second.centerX.coerceIn(first.left, first.right)
    return listOf(
        MeasurementLine(MeasurementSide.LEFT, second.left, y, first.left, y),
        MeasurementLine(MeasurementSide.RIGHT, second.right, y, first.right, y),
        MeasurementLine(MeasurementSide.TOP, x, second.top, x, first.top),
        MeasurementLine(MeasurementSide.BOTTOM, x, second.bottom, x, first.bottom),
    )
}
