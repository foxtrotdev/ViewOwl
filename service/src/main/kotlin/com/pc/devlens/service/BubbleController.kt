package com.pc.devlens.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.ImageView
import com.pc.devlens.core.data.SettingsRepository
import kotlin.math.abs
import kotlin.math.roundToInt

class BubbleController(
    private val service: AccessibilityService,
    private val settings: SettingsRepository,
    private val onClick: () -> Unit,
) {
    private val windowManager = service.getSystemService(WindowManager::class.java)
    private var view: ImageView? = null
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

    private fun buildView(): ImageView {
        val size = dp(56)
        val bubble = ImageView(service).apply {
            setImageResource(com.pc.devlens.service.R.drawable.ic_lens_bubble)
            imageTintList = ColorStateList.valueOf(Color.parseColor("#7CF5C4"))
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            contentDescription = "DevLens inspect"
            setPadding(dp(14), dp(14), dp(14), dp(14))
            elevation = dp(8).toFloat()
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#161B22"))
                setStroke(dp(2), Color.parseColor("#7CF5C4"))
            }
            layoutParams = android.widget.FrameLayout.LayoutParams(size, size)
            setOnTouchListener(DragTouchListener())
        }
        return bubble
    }

    private fun buildParams(): WindowManager.LayoutParams {
        val position = settings.bubblePosition()
        val metrics = service.resources.displayMetrics
        val size = dp(56)
        val defaultX = dp(16)
        val defaultY = (metrics.heightPixels * 0.28f).roundToInt()
        val x = (if (position.x == 0 && position.y == 0) defaultX else position.x)
            .coerceIn(0, (metrics.widthPixels - size).coerceAtLeast(0))
        val y = (if (position.x == 0 && position.y == 0) defaultY else position.y)
            .coerceIn(0, (metrics.heightPixels - size).coerceAtLeast(0))

        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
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
                        val size = dp(56)
                        layout.x = (startX + dx).roundToInt()
                            .coerceIn(0, (metrics.widthPixels - size).coerceAtLeast(0))
                        layout.y = (startY + dy).roundToInt()
                            .coerceIn(0, (metrics.heightPixels - size).coerceAtLeast(0))
                        runCatching { windowManager.updateViewLayout(v, layout) }
                    }
                }

                MotionEvent.ACTION_UP -> {
                    if (dragging) {
                        settings.setBubblePosition(layout.x, layout.y)
                    } else {
                        onClick()
                    }
                }

                MotionEvent.ACTION_CANCEL -> Unit
            }
            return true
        }
    }

    private fun dp(value: Int): Int =
        (value * service.resources.displayMetrics.density).roundToInt()
}
