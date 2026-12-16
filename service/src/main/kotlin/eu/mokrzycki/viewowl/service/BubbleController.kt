package eu.mokrzycki.viewowl.service

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import eu.mokrzycki.viewowl.core.data.SettingsRepository
import eu.mokrzycki.viewowl.core.designsystem.R as DesignSystemR
import eu.mokrzycki.viewowl.service.bubble.BubbleGeometry
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Round owl bubble docked to the left screen edge. It stays out of the way,
 * can be dragged vertically, and a tap starts the inspection. The Home switch
 * controls it.
 */
class BubbleController(
    private val service: AccessibilityService,
    private val settings: SettingsRepository,
    private val onClick: () -> Unit,
) {
    private val windowManager = service.getSystemService(WindowManager::class.java)
    private var view: FrameLayout? = null
    private var params: WindowManager.LayoutParams? = null

    private var enabled = settings.bubbleEnabled.value
    private var visible = true

    fun setEnabled(value: Boolean) {
        enabled = value
        if (!value) hide() else if (visible) show()
    }

    fun setVisible(value: Boolean) {
        visible = value
        if (value && enabled) show() else hide()
    }

    fun refresh() {
        if (enabled && visible) {
            hide()
            show()
        }
    }

    fun show() {
        if (!enabled || !visible || view != null) return
        val bubble = buildView()
        val layoutParams = buildParams()
        view = bubble
        params = layoutParams
        try {
            windowManager.addView(bubble, layoutParams)
        } catch (_: WindowManager.BadTokenException) {
            view = null
            params = null
        } catch (_: IllegalStateException) {
            view = null
            params = null
        }
    }

    fun hide() {
        val current = view ?: return
        try {
            windowManager.removeView(current)
        } catch (_: IllegalArgumentException) {
            // Already removed.
        }
        view = null
        params = null
    }

    fun destroy() {
        hide()
    }

    private fun buildView(): FrameLayout {
        val ink = service.getColor(DesignSystemR.color.viewowl_gray)
        val outline = ink.withAlpha(OUTLINE_ALPHA)
        val inner = dp(INNER_SIZE)
        val padding = dp(INNER_PADDING)
        val corner = dp(BUBBLE_HEIGHT / 2).toFloat()
        return FrameLayout(service).apply {
            elevation = dp(8).toFloat()
            background = GradientDrawable().apply {
                cornerRadii = floatArrayOf(0f, 0f, corner, corner, corner, corner, 0f, 0f)
                setColor(Color.WHITE)
                setStroke(dp(1), outline)
            }
            contentDescription = service.getString(R.string.inspect_screen)
            tooltipText = contentDescription
            setOnClickListener { onClick() }
            setOnTouchListener(DragTouchListener())
            addView(
                ImageView(service).apply {
                    setImageResource(DesignSystemR.drawable.ic_viewowl)
                    scaleType = ImageView.ScaleType.CENTER_INSIDE
                    setPadding(padding, padding, padding, padding)
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(service.getColor(DesignSystemR.color.viewowl_navy))
                    }
                },
                FrameLayout.LayoutParams(inner, inner, Gravity.CENTER),
            )
        }
    }

    private fun buildParams(): WindowManager.LayoutParams {
        val saved = settings.bubblePosition()
        val maxY = maxBubbleY()
        val position = BubbleGeometry.initial(
            savedY = saved.y,
            defaultY = (screenHeight() * 0.28f).roundToInt(),
            maxY = maxY,
        )
        return WindowManager.LayoutParams(
            dp(BUBBLE_WIDTH),
            dp(BUBBLE_HEIGHT),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = position.y
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        }
    }

    private inner class DragTouchListener : View.OnTouchListener {
        private var downY = 0f
        private var startY = 0
        private var dragging = false
        private val slop = ViewConfiguration.get(service).scaledTouchSlop

        override fun onTouch(v: View, event: MotionEvent): Boolean {
            val layout = params ?: return false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downY = event.rawY
                    startY = layout.y
                    dragging = false
                }

                MotionEvent.ACTION_MOVE -> {
                    val dy = event.rawY - downY
                    if (!dragging && abs(dy) > slop) dragging = true
                    if (dragging) {
                        layout.y = BubbleGeometry.verticalDrag(startY, dy, maxBubbleY())
                        view?.let { bubble ->
                            runCatching { windowManager.updateViewLayout(bubble, layout) }
                        }
                    }
                }

                MotionEvent.ACTION_UP -> {
                    if (dragging) {
                        settings.setBubblePosition(0, layout.y)
                    } else {
                        v.performClick()
                    }
                }

                MotionEvent.ACTION_CANCEL -> Unit
            }
            return true
        }
    }

    private fun screenHeight(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager.currentWindowMetrics.bounds.height()
        } else {
            service.resources.displayMetrics.heightPixels
        }

    private fun maxBubbleY(): Int {
        val navigationBarHeight = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager.currentWindowMetrics.windowInsets
                .getInsets(WindowInsets.Type.navigationBars())
                .bottom
        } else {
            0
        }
        return (screenHeight() - navigationBarHeight - dp(BUBBLE_HEIGHT)).coerceAtLeast(0)
    }

    private fun dp(value: Int): Int =
        (value * service.resources.displayMetrics.density).roundToInt()

    private fun Int.withAlpha(alpha: Int): Int = (this and 0x00FFFFFF) or (alpha shl 24)

    private companion object {
        const val BUBBLE_WIDTH = 48
        const val BUBBLE_HEIGHT = 52
        const val INNER_SIZE = 40
        const val INNER_PADDING = 3

        /** 24% — odpowiednik outlineVariant w kartach aplikacji. */
        const val OUTLINE_ALPHA = 0x3D
    }
}
