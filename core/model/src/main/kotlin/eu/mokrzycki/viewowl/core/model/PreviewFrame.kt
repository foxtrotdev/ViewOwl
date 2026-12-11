package eu.mokrzycki.viewowl.core.model

import kotlin.math.roundToInt

class PreviewFrame private constructor(
    val bounds: IntRect,
    private val screenWidth: Int,
    private val screenHeight: Int,
) {
    data class ScreenPoint(val x: Int, val y: Int)

    val scaleX: Float get() = bounds.width.toFloat() / screenWidth
    val scaleY: Float get() = bounds.height.toFloat() / screenHeight

    fun screenPoint(x: Float, y: Float): ScreenPoint? {
        if (x < bounds.left || x >= bounds.right || y < bounds.top || y >= bounds.bottom) return null
        return ScreenPoint(
            x = ((x - bounds.left) / scaleX).toInt().coerceIn(0, screenWidth - 1),
            y = ((y - bounds.top) / scaleY).toInt().coerceIn(0, screenHeight - 1),
        )
    }

    fun magnify(paneWidth: Int, paneHeight: Int, factor: Float, anchor: ScreenPoint? = null): PreviewFrame {
        if (bounds.isEmpty) return this
        val focus = anchor ?: ScreenPoint(screenWidth / 2, screenHeight / 2)
        val width = (bounds.width * factor).roundToInt()
        val height = (bounds.height * factor).roundToInt()
        val left = (bounds.left + focus.x * (scaleX - width.toFloat() / screenWidth)).roundToInt()
        val top = (bounds.top + focus.y * (scaleY - height.toFloat() / screenHeight)).roundToInt()
        return PreviewFrame(IntRect(left, top, left + width, top + height), screenWidth, screenHeight)
            .pan(paneWidth, paneHeight, 0f, 0f)
    }

    fun pan(paneWidth: Int, paneHeight: Int, dx: Float, dy: Float): PreviewFrame {
        val width = bounds.width
        val height = bounds.height
        val left = if (width <= paneWidth) (paneWidth - width) / 2
        else (bounds.left + dx).roundToInt().coerceIn(paneWidth - width, 0)
        val top = if (height <= paneHeight) 0
        else (bounds.top + dy).roundToInt().coerceIn(paneHeight - height, 0)
        return PreviewFrame(IntRect(left, top, left + width, top + height), screenWidth, screenHeight)
    }

    companion object {
        fun fit(screenWidth: Int, screenHeight: Int, paneWidth: Int, paneHeight: Int): PreviewFrame {
            if (screenWidth <= 0 || screenHeight <= 0 || paneWidth <= 0 || paneHeight <= 0) {
                return PreviewFrame(IntRect.EMPTY, 1, 1)
            }
            val scale = minOf(paneWidth.toFloat() / screenWidth, paneHeight.toFloat() / screenHeight)
            val width = (screenWidth * scale).roundToInt().coerceIn(1, paneWidth)
            val height = (screenHeight * scale).roundToInt().coerceIn(1, paneHeight)
            val left = (paneWidth - width) / 2
            return PreviewFrame(IntRect(left, 0, left + width, height), screenWidth, screenHeight)
        }
    }
}
