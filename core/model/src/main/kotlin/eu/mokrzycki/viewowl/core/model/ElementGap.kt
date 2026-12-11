package eu.mokrzycki.viewowl.core.model

import kotlin.math.abs

fun pixelsToDp(pixels: Int, density: Float): Float =
    pixels / (density.takeIf { it.isFinite() && it > 0f } ?: 1f)

data class ElementGap(val fromX: Int, val fromY: Int, val toX: Int, val toY: Int) {
    val horizontalPx: Int get() = abs(toX - fromX)
    val verticalPx: Int get() = abs(toY - fromY)

    companion object {
        fun between(first: IntRect, second: IntRect): ElementGap? {
            if (first.isEmpty || second.isEmpty) return null
            val (fromX, toX) = closestPoints(first.left..first.right, second.left..second.right)
            val (fromY, toY) = closestPoints(first.top..first.bottom, second.top..second.bottom)
            return ElementGap(fromX, fromY, toX, toY)
        }

        private fun closestPoints(first: IntRange, second: IntRange): Pair<Int, Int> = when {
            first.last < second.first -> first.last to second.first
            second.last < first.first -> first.first to second.last
            else -> {
                val start = maxOf(first.first, second.first)
                val end = minOf(first.last, second.last)
                val center = start + (end - start) / 2
                center to center
            }
        }
    }
}

/**
 * Edge deltas of the second element relative to the first, in pixels.
 * Zero means the edges are aligned; the sign shows the direction.
 */
data class EdgeOffsets(val left: Int, val right: Int, val top: Int, val bottom: Int) {
    val alignedLeft: Boolean get() = left == 0
    val alignedRight: Boolean get() = right == 0
    val alignedTop: Boolean get() = top == 0
    val alignedBottom: Boolean get() = bottom == 0
}

fun edgeOffsets(first: IntRect, second: IntRect): EdgeOffsets? {
    if (first.isEmpty || second.isEmpty) return null
    return EdgeOffsets(
        left = second.left - first.left,
        right = second.right - first.right,
        top = second.top - first.top,
        bottom = second.bottom - first.bottom,
    )
}
