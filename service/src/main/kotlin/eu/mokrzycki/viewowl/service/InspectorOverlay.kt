package eu.mokrzycki.viewowl.service

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.feature.inspector.overlay.InspectorOverlayContent

/**
 * Hosts the Compose inspector in an accessibility overlay window.
 * The captured app screen remains visible behind the panel; no Activity is started.
 */
class InspectorOverlay(
    private val service: AccessibilityService,
    private val snapshot: InspectionSnapshot,
    private val onClose: () -> Unit,
    private val onPickAgain: () -> Unit,
    private val onSelected: (Int) -> Unit,
    private val onCopyJson: (String) -> Unit,
    private val onShareJson: (String) -> Unit,
    private val onShareCapture: (Int?) -> Unit,
    private val onOpenAppInfo: (String) -> Unit,
    private val onUninstall: (String) -> Unit,
) {
    private val windowManager = service.getSystemService(WindowManager::class.java)
    private val lifecycleOwner = OverlayLifecycleOwner()
    private var root: FrameLayout? = null
    private var shown = false

    fun show() {
        if (shown) return
        val frame = FrameLayout(service).apply {
            setBackgroundColor(Color.TRANSPARENT)
        }
        OverlayViewOwners.attach(frame, lifecycleOwner)
        lifecycleOwner.onCreate()

        val compose = ComposeView(service).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                InspectorOverlayContent(
                    snapshot = snapshot,
                    onSelected = onSelected,
                    onOpenAppInfo = onOpenAppInfo,
                    onUninstall = onUninstall,
                    onCopyJson = onCopyJson,
                    onShareJson = onShareJson,
                    onShareCapture = onShareCapture,
                    onPickAgain = onPickAgain,
                    onClose = onClose,
                )
            }
        }
        frame.addView(
            compose,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )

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
            windowManager.addView(frame, params)
            root = frame
            shown = true
            lifecycleOwner.onStart()
            lifecycleOwner.onResume()
        } catch (_: WindowManager.BadTokenException) {
            lifecycleOwner.onDestroy()
            onClose()
        } catch (_: IllegalStateException) {
            lifecycleOwner.onDestroy()
            onClose()
        }
    }

    fun destroy() {
        if (!shown) return
        val view = root
        root = null
        shown = false
        try {
            if (view != null) windowManager.removeView(view)
        } catch (_: IllegalArgumentException) {
            // Already detached.
        }
        lifecycleOwner.onDestroy()
    }
}
