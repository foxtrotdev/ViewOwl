package eu.mokrzycki.viewowl.core.model

/**
 * Pure Kotlin rectangle in screen pixels. Kept independent from android.graphics.Rect
 * so the whole inspection domain can be unit-tested on the JVM.
 */
data class IntRect(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
) {
    val width: Int get() = (right - left).coerceAtLeast(0)
    val height: Int get() = (bottom - top).coerceAtLeast(0)
    val area: Int get() = width * height
    val isEmpty: Boolean get() = width == 0 || height == 0
    val centerX: Int get() = left + width / 2
    val centerY: Int get() = top + height / 2

    fun contains(x: Int, y: Int): Boolean =
        !isEmpty && x >= left && x < right && y >= top && y < bottom

    fun contains(other: IntRect): Boolean =
        !other.isEmpty && other.left >= left && other.top >= top &&
            other.right <= right && other.bottom <= bottom

    fun intersects(other: IntRect): Boolean =
        !isEmpty && !other.isEmpty &&
            left < other.right && other.left < right &&
            top < other.bottom && other.top < bottom

    fun intersectionArea(other: IntRect): Int {
        if (!intersects(other)) return 0
        val w = minOf(right, other.right) - maxOf(left, other.left)
        val h = minOf(bottom, other.bottom) - maxOf(top, other.top)
        return (w.coerceAtLeast(0)) * (h.coerceAtLeast(0))
    }

    fun inset(dx: Int, dy: Int): IntRect =
        IntRect(left + dx, top + dy, right - dx, bottom - dy)

    override fun toString(): String = "$left,$top → $right,$bottom"

    companion object {
        val EMPTY = IntRect(0, 0, 0, 0)
    }
}
