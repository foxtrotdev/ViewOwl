package com.pc.devlens.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.pc.devlens.core.model.HitTester
import com.pc.devlens.core.model.InspectionSnapshot
import com.pc.devlens.core.model.NodeSnapshot
import kotlin.math.roundToInt

class PickerOverlay(
    private val service: AccessibilityService,
    private val snapshot: InspectionSnapshot,
    private val onCancel: () -> Unit,
    private val onDetails: (Int) -> Unit,
) {
    private val windowManager = service.getSystemService(WindowManager::class.java)
    private val root = FrameLayout(service)
    private val highlight = HighlightView(service)
    private var hintView: TextView? = null
    private var topDetails: TextView? = null
    private var selected: NodeSnapshot? = null
    private var shown = false

    init {
        build()
    }

    fun show() {
        if (shown) return
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        }
        try {
            windowManager.addView(root, params)
            shown = true
        } catch (_: WindowManager.BadTokenException) {
            onCancel()
        } catch (_: IllegalStateException) {
            onCancel()
        }
    }

    fun destroy() {
        if (!shown) return
        try {
            windowManager.removeView(root)
        } catch (_: IllegalArgumentException) {
            // Already removed.
        }
        shown = false
    }

    private fun build() {
        root.setBackgroundColor(Color.parseColor("#22000000"))
        root.isClickable = true
        root.addView(
            highlight,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )
        root.setOnTouchListener { _, event ->
            if (event.actionMasked == MotionEvent.ACTION_UP) {
                pick(event.rawX, event.rawY)
            }
            true
        }

        val topBar = LinearLayout(service).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(10), dp(8), dp(10))
            background = rounded("#F21B1B1F", dp(24), "#4D7CF5C4")
            isClickable = true
            setOnClickListener { }
        }
        val hint = TextView(service).apply {
            text = "Tap an element to inspect"
            setTextColor(Color.WHITE)
            textSize = 14f
            typeface = Typeface.MONOSPACE
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        }
        val details = TextView(service).apply {
            text = "Details"
            setTextColor(Color.parseColor("#7CF5C4"))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(10), dp(4), dp(10), dp(4))
            isClickable = true
            visibility = View.GONE
            setOnClickListener {
                Log.d("DevLens", "Top details tapped")
                selected?.uid?.let(onDetails)
            }
        }
        val close = TextView(service).apply {
            text = "  ✕  "
            setTextColor(Color.parseColor("#7CF5C4"))
            textSize = 18f
            isClickable = true
            setOnClickListener { onCancel() }
        }
        topBar.addView(hint, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        topBar.addView(details, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        topBar.addView(close, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        root.addView(
            topBar,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP,
            ).apply {
                topMargin = dp(56)
                leftMargin = dp(16)
                rightMargin = dp(16)
            },
        )

        hintView = hint
        topDetails = details
    }

    private fun pick(x: Float, y: Float) {
        val node = HitTester.findNodeAt(snapshot, x.roundToInt(), y.roundToInt())
        Log.d("DevLens", "Picker tap x=$x y=$y -> ${node?.className ?: "no node"}")
        if (node == null) {
            Toast.makeText(service, "No view at this point", Toast.LENGTH_SHORT).show()
            return
        }
        selected = node
        highlight.node = node
        highlight.invalidate()
        hintView?.text = buildString {
            append(node.shortClass)
            node.shortId?.let { append("  #").append(it) }
        }
        topDetails?.visibility = View.VISIBLE
    }

    private fun rounded(fill: String, radius: Int, stroke: String?): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius.toFloat()
            setColor(Color.parseColor(fill))
            if (stroke != null) setStroke(dp(1), Color.parseColor(stroke))
        }

    private fun dp(value: Int): Int =
        (value * service.resources.displayMetrics.density).roundToInt()

    private class HighlightView(context: Context) : View(context) {
        var node: NodeSnapshot? = null

        private val fill = Paint().apply {
            color = Color.argb(42, 124, 245, 196)
            style = Paint.Style.FILL
        }
        private val stroke = Paint().apply {
            color = Color.parseColor("#7CF5C4")
            style = Paint.Style.STROKE
            strokeWidth = 2f * resources.displayMetrics.density
            isAntiAlias = true
        }
        private val labelBackground = Paint().apply {
            color = Color.argb(210, 14, 17, 22)
            style = Paint.Style.FILL
        }
        private val labelPaint = Paint().apply {
            color = Color.WHITE
            textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                11f,
                resources.displayMetrics,
            )
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val current = node ?: return
            val bounds = current.bounds
            canvas.drawRect(
                bounds.left.toFloat(),
                bounds.top.toFloat(),
                bounds.right.toFloat(),
                bounds.bottom.toFloat(),
                fill,
            )
            canvas.drawRect(
                bounds.left.toFloat(),
                bounds.top.toFloat(),
                bounds.right.toFloat(),
                bounds.bottom.toFloat(),
                stroke,
            )

            val label = buildString {
                append(current.shortClass)
                current.shortId?.let { append(" #").append(it) }
            }.take(48)
            val textWidth = labelPaint.measureText(label)
            val textHeight = labelPaint.textSize
            val padding = 4f * resources.displayMetrics.density
            val topSafe = 112f * resources.displayMetrics.density
            val labelTop = if (bounds.top < topSafe) {
                bounds.top + padding
            } else {
                bounds.top - textHeight - padding * 2
            }.coerceAtLeast(0f)
            val labelLeft = bounds.left.toFloat()
                .coerceAtMost((canvas.width - textWidth - padding * 2).coerceAtLeast(0f))
            canvas.drawRect(
                labelLeft,
                labelTop,
                labelLeft + textWidth + padding * 2,
                labelTop + textHeight + padding * 2,
                labelBackground,
            )
            canvas.drawText(
                label,
                labelLeft + padding,
                labelTop + textHeight + padding / 2,
                labelPaint,
            )
        }
    }
}
