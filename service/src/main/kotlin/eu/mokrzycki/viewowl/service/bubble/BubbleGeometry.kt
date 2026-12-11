package eu.mokrzycki.viewowl.service.bubble

import kotlin.math.roundToInt

/** Screen position of the floating lens in pixels. */
data class BubblePosition(val x: Int, val y: Int)

/**
 * Layout maths for the floating lens, kept free of Android classes so it can be
 * unit tested on the JVM: saved/default position and drag clamping.
 */
object BubbleGeometry {

    fun initial(savedX: Int, savedY: Int, defaultX: Int, defaultY: Int): BubblePosition =
        if (savedX == 0 && savedY == 0) {
            BubblePosition(defaultX, defaultY)
        } else {
            BubblePosition(savedX, savedY)
        }

    fun clamp(position: BubblePosition, maxX: Int, maxY: Int): BubblePosition =
        BubblePosition(
            position.x.coerceIn(0, maxX.coerceAtLeast(0)),
            position.y.coerceIn(0, maxY.coerceAtLeast(0)),
        )

    fun drag(start: BubblePosition, dx: Float, dy: Float, maxX: Int, maxY: Int): BubblePosition =
        clamp(
            BubblePosition(start.x + dx.roundToInt(), start.y + dy.roundToInt()),
            maxX,
            maxY,
        )
}
