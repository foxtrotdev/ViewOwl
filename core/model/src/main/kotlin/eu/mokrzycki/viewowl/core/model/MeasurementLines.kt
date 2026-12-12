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
 * Lines between the facing edges of two elements, drawn so that a line never
 * crosses the content of either one:
 * - nested elements get the padding on all four sides,
 * - elements that sit next to each other get a single line in the gap between
 *   their nearest edges,
 * - elements that are apart on both axes get the horizontal and vertical
 *   component in the free band between them,
 * - a partial overlap on both axes has no free space to measure.
 */
fun measurementLines(first: IntRect, second: IntRect): List<MeasurementLine> {
    if (first.isEmpty || second.isEmpty) return emptyList()
    val horizontal = relation(first.left, first.right, second.left, second.right)
    val vertical = relation(first.top, first.bottom, second.top, second.bottom)
    val x = midpoint(first.left, first.right, second.left, second.right)
    val y = midpoint(first.top, first.bottom, second.top, second.bottom)
    val lines = mutableListOf<MeasurementLine>()

    when {
        vertical == Relation.DISJOINT && horizontal == Relation.DISJOINT ->
            lines += cornerLines(first, second)
        vertical == Relation.DISJOINT && horizontal != Relation.DISJOINT ->
            lines += gapLine(first, second, vertical = true, coordinate = x)
        horizontal == Relation.DISJOINT && vertical != Relation.DISJOINT ->
            lines += gapLine(first, second, vertical = false, coordinate = y)
        vertical == Relation.NESTED && horizontal == Relation.NESTED -> {
            lines += MeasurementLine(
                MeasurementSide.TOP, x, maxOf(first.top, second.top), x, minOf(first.top, second.top),
            )
            lines += MeasurementLine(
                MeasurementSide.BOTTOM, x, minOf(first.bottom, second.bottom), x, maxOf(first.bottom, second.bottom),
            )
            lines += MeasurementLine(
                MeasurementSide.LEFT, maxOf(first.left, second.left), y, minOf(first.left, second.left), y,
            )
            lines += MeasurementLine(
                MeasurementSide.RIGHT, minOf(first.right, second.right), y, maxOf(first.right, second.right), y,
            )
        }
    }

    return lines.filter { it.distancePx > 0 }
}

private enum class Relation { DISJOINT, NESTED, PARTIAL }

private fun relation(aLow: Int, aHigh: Int, bLow: Int, bHigh: Int): Relation = when {
    aHigh <= bLow || bHigh <= aLow -> Relation.DISJOINT
    bLow >= aLow && bHigh <= aHigh -> Relation.NESTED
    aLow >= bLow && aHigh <= bHigh -> Relation.NESTED
    else -> Relation.PARTIAL
}

private fun midpoint(aLow: Int, aHigh: Int, bLow: Int, bHigh: Int): Int {
    val low = maxOf(aLow, bLow)
    val high = minOf(aHigh, bHigh)
    return low + (high - low) / 2
}

private fun gapLine(
    first: IntRect,
    second: IntRect,
    vertical: Boolean,
    coordinate: Int,
): MeasurementLine = if (vertical) {
    if (second.top >= first.bottom) {
        MeasurementLine(MeasurementSide.TOP, coordinate, second.top, coordinate, first.bottom)
    } else {
        MeasurementLine(MeasurementSide.BOTTOM, coordinate, second.bottom, coordinate, first.top)
    }
} else {
    if (second.left >= first.right) {
        MeasurementLine(MeasurementSide.LEFT, second.left, coordinate, first.right, coordinate)
    } else {
        MeasurementLine(MeasurementSide.RIGHT, second.right, coordinate, first.left, coordinate)
    }
}

/**
 * Horizontal and vertical component of the distance between two elements that
 * are apart on both axes. The lines form an elbow between the nearest corners,
 * so each value is the exact gap between the facing edges.
 */
private fun cornerLines(first: IntRect, second: IntRect): List<MeasurementLine> {
    val secondIsLeft = second.centerX < first.centerX
    val secondIsAbove = second.centerY < first.centerY
    val secondX = if (secondIsLeft) second.right else second.left
    val firstX = if (secondIsLeft) first.left else first.right
    val secondY = if (secondIsAbove) second.bottom else second.top
    val firstY = if (secondIsAbove) first.top else first.bottom

    return listOf(
        MeasurementLine(
            if (secondIsLeft) MeasurementSide.RIGHT else MeasurementSide.LEFT,
            secondX,
            secondY,
            firstX,
            secondY,
        ),
        MeasurementLine(
            if (secondIsAbove) MeasurementSide.BOTTOM else MeasurementSide.TOP,
            firstX,
            secondY,
            firstX,
            firstY,
        ),
    )
}
