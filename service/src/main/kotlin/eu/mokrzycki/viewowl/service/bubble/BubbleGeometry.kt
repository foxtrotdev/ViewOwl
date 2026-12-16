package eu.mokrzycki.viewowl.service.bubble

import kotlin.math.roundToInt

/** Screen position of the floating side handle in pixels. */
data class BubblePosition(val x: Int, val y: Int)

/**
 * Layout maths for the floating side handle, kept free of Android classes so it
 * can be unit tested on the JVM: saved/default position and vertical drag clamping.
 */
object BubbleGeometry {

    fun initial(savedY: Int, defaultY: Int, maxY: Int): BubblePosition {
        val y = (if (savedY == UNSET_Y) defaultY else savedY).coerceIn(0, maxY.coerceAtLeast(0))
        return BubblePosition(0, y)
    }

    fun verticalDrag(startY: Int, dy: Float, maxY: Int): Int =
        (startY + dy.roundToInt()).coerceIn(0, maxY.coerceAtLeast(0))

    const val UNSET_Y = -1
}
