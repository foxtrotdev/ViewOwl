package eu.mokrzycki.viewowl.service

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.KeyEvent
import android.view.WindowInsets
import android.view.WindowManager
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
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
    private val onShareScreenshot: () -> Unit,
    private val onShareCapture: (Int?) -> Unit,
    private val onOpenAppInfo: (String) -> Unit,
    private val onUninstall: (String) -> Unit,
    private val onOpenPlayStore: (String) -> Unit,
) {
    private val windowManager = service.getSystemService(WindowManager::class.java)
    private val lifecycleOwner = OverlayLifecycleOwner()
    private var root: FrameLayout? = null
    private var backUnregister: (() -> Unit)? = null
    private var shown = false

    fun show() {
        if (shown) return
        val windowFit = windowMetrics()
        val frame = object : FrameLayout(service) {
            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                if (handleOverlayBackKey(event.keyCode, event.action) { post(onClose) }) return true
                return super.dispatchKeyEvent(event)
            }
        }.apply {
            setBackgroundColor(Color.TRANSPARENT)
            isFocusable = true
            isFocusableInTouchMode = true
        }
        OverlayViewOwners.attach(frame, lifecycleOwner)
        lifecycleOwner.onCreate()
        lifecycleOwner.onStart()
        lifecycleOwner.onResume()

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
                    navigationBarHeightPx = windowFit.navigationBarHeight,
                    onShareScreenshot = onShareScreenshot,
                    onOpenPlayStore = onOpenPlayStore,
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
            windowFit.height,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            y = windowFit.top
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        }

        try {
            windowManager.addView(frame, params)
            root = frame
            shown = true
            frame.requestFocus()
            registerBackCallback(frame)
        } catch (_: WindowManager.BadTokenException) {
            lifecycleOwner.onDestroy()
            onClose()
        } catch (_: IllegalStateException) {
            lifecycleOwner.onDestroy()
            onClose()
        }
    }

    private fun windowMetrics(): WindowFit {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val metrics = windowManager.currentWindowMetrics
            val statusBarHeight = metrics.windowInsets
                .getInsets(WindowInsets.Type.statusBars())
                .top
            val navigationBarHeight = metrics.windowInsets
                .getInsets(WindowInsets.Type.navigationBars())
                .bottom
            val height = (metrics.bounds.height() - statusBarHeight - navigationBarHeight).coerceAtLeast(1)
            return WindowFit(height, statusBarHeight, navigationBarHeight)
        }
        return WindowFit(WindowManager.LayoutParams.MATCH_PARENT, 0, 0)
    }

    private data class WindowFit(
        val height: Int,
        val top: Int,
        val navigationBarHeight: Int,
    )

    private fun registerBackCallback(frame: FrameLayout) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val dispatcher = frame.findOnBackInvokedDispatcher() ?: return
        val callback = OnBackInvokedCallback { onClose() }
        dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback)
        backUnregister = { dispatcher.unregisterOnBackInvokedCallback(callback) }
    }

    fun destroy() {
        if (!shown) return
        backUnregister?.invoke()
        backUnregister = null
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

internal fun handleOverlayBackKey(
    keyCode: Int,
    action: Int,
    onDismiss: () -> Unit,
): Boolean {
    if (keyCode != KeyEvent.KEYCODE_BACK) return false
    if (action == KeyEvent.ACTION_UP) onDismiss()
    return true
}
