package eu.mokrzycki.viewowl.service

import android.accessibilityservice.AccessibilityService
import android.content.res.ColorStateList
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import eu.mokrzycki.viewowl.core.data.SettingsRepository
import eu.mokrzycki.viewowl.core.designsystem.R as DesignSystemR
import eu.mokrzycki.viewowl.service.bubble.BubbleGeometry
import eu.mokrzycki.viewowl.service.bubble.BubblePosition
import kotlin.math.abs
import kotlin.math.roundToInt

class BubbleController(
    private val service: AccessibilityService,
    private val settings: SettingsRepository,
    private val onClick: () -> Unit,
) {
    private val windowManager = service.getSystemService(WindowManager::class.java)
    private var view: LinearLayout? = null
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

    private fun buildView(): LinearLayout {
        val accent = service.getColor(DesignSystemR.color.viewowl_amber)
        val ink = service.getColor(DesignSystemR.color.viewowl_gray)
        // Same proportions as app cards: subtle outline, accent on the icon only.
        val outline = ink.withAlpha(OUTLINE_ALPHA)
        val secondary = ink.withAlpha(SECONDARY_ALPHA)
        return LinearLayout(service).apply {
            orientation = LinearLayout.HORIZONTAL
            elevation = dp(10).toFloat()
            background = GradientDrawable().apply {
                cornerRadius = dp(BUTTON_SIZE / 2).toFloat()
                setColor(service.getColor(DesignSystemR.color.viewowl_navy))
                setStroke(dp(1), outline)
            }
            addView(ImageView(service).apply {
                setImageResource(R.drawable.ic_lens_bubble)
                imageTintList = ColorStateList.valueOf(accent)
                contentDescription = service.getString(R.string.inspect_screen)
                tooltipText = contentDescription
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(dp(12), dp(12), dp(12), dp(12))
                setOnClickListener { onClick() }
                setOnTouchListener(DragTouchListener())
            }, LinearLayout.LayoutParams(dp(BUTTON_SIZE), dp(BUTTON_SIZE)))
            addView(ImageView(service).apply {
                setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
                imageTintList = ColorStateList.valueOf(secondary)
                contentDescription = service.getString(R.string.hide_floating_lens)
                tooltipText = contentDescription
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(dp(14), dp(14), dp(14), dp(14))
                setOnClickListener {
                    settings.setBubbleEnabled(false)
                    android.widget.Toast.makeText(
                        service,
                        R.string.floating_lens_hidden,
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
            }, LinearLayout.LayoutParams(dp(BUTTON_SIZE), dp(BUTTON_SIZE)))
        }
    }

    private fun buildParams(): WindowManager.LayoutParams {
        val saved = settings.bubblePosition()
        val metrics = service.resources.displayMetrics
        val maxX = metrics.widthPixels - dp(DOCK_WIDTH)
        val maxY = metrics.heightPixels - dp(BUTTON_SIZE)
        val position = BubbleGeometry.clamp(
            BubbleGeometry.initial(
                savedX = saved.x,
                savedY = saved.y,
                defaultX = dp(16),
                defaultY = (metrics.heightPixels * 0.28f).roundToInt(),
            ),
            maxX = maxX,
            maxY = maxY,
        )
        val x = position.x
        val y = position.y

        return WindowManager.LayoutParams(
            dp(DOCK_WIDTH),
            dp(BUTTON_SIZE),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            this.x = x
            this.y = y
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        }
    }

    private inner class DragTouchListener : View.OnTouchListener {
        private var downX = 0f
        private var downY = 0f
        private var startX = 0
        private var startY = 0
        private var dragging = false
        private val slop = ViewConfiguration.get(service).scaledTouchSlop

        override fun onTouch(v: View, event: MotionEvent): Boolean {
            val layout = params ?: return false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startX = layout.x
                    startY = layout.y
                    dragging = false
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downX
                    val dy = event.rawY - downY
                    if (!dragging && (abs(dx) > slop || abs(dy) > slop)) dragging = true
                    if (dragging) {
                        val metrics = service.resources.displayMetrics
                        val moved = BubbleGeometry.drag(
                            start = BubblePosition(startX, startY),
                            dx = dx,
                            dy = dy,
                            maxX = metrics.widthPixels - dp(DOCK_WIDTH),
                            maxY = metrics.heightPixels - dp(BUTTON_SIZE),
                        )
                        layout.x = moved.x
                        layout.y = moved.y
                        view?.let { dock -> runCatching { windowManager.updateViewLayout(dock, layout) } }
                    }
                }

                MotionEvent.ACTION_UP -> {
                    if (dragging) {
                        settings.setBubblePosition(layout.x, layout.y)
                    } else {
                        v.performClick()
                    }
                }

                MotionEvent.ACTION_CANCEL -> Unit
            }
            return true
        }
    }

    private fun dp(value: Int): Int =
        (value * service.resources.displayMetrics.density).roundToInt()

    private fun Int.withAlpha(alpha: Int): Int = (this and 0x00FFFFFF) or (alpha shl 24)

    private companion object {
        const val BUTTON_SIZE = 48
        const val DOCK_WIDTH = BUTTON_SIZE * 2

        /** 24% — odpowiednik outlineVariant w kartach aplikacji. */
        const val OUTLINE_ALPHA = 0x3D

        /** 72% — the close icon is secondary to the lens. */
        const val SECONDARY_ALPHA = 0xB8
    }
}
