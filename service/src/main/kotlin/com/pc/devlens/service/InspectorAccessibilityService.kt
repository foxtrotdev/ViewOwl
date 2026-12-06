package com.pc.devlens.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.ScreenshotResult
import android.accessibilityservice.AccessibilityService.TakeScreenshotCallback
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import com.pc.devlens.core.data.AppInfoRepository
import com.pc.devlens.core.data.DeviceInfoProvider
import com.pc.devlens.core.data.InspectionRepository
import com.pc.devlens.core.data.InspectorNavigator
import com.pc.devlens.core.data.SettingsRepository
import com.pc.devlens.core.inspection.SnapshotCapture
import com.pc.devlens.core.model.InspectionSnapshot
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executor
import javax.inject.Inject

@AndroidEntryPoint
class InspectorAccessibilityService : AccessibilityService() {

    @Inject lateinit var controller: AccessibilityInspectorController
    @Inject lateinit var repository: InspectionRepository
    @Inject lateinit var settings: SettingsRepository
    @Inject lateinit var navigator: InspectorNavigator
    @Inject lateinit var appInfoRepository: AppInfoRepository
    @Inject lateinit var deviceInfoProvider: DeviceInfoProvider

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var bubbleJob: Job? = null
    private var bubble: BubbleController? = null
    private var picker: PickerOverlay? = null
    private var currentSnapshot: InspectionSnapshot? = null
    private var picking = false
    private var detailsHandled = false
    private var ownAppForeground = false
    private var lastPackage: String? = null
    private var lastActivity: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.i(TAG, "Accessibility service connected")
        controller.attach(this)
        if (bubble == null) {
            bubble = BubbleController(this, settings) { startPick() }
        }
        bubble?.show()
        bubbleJob?.cancel()
        bubbleJob = scope.launch {
            settings.bubbleEnabled.collectLatest { enabled ->
                bubble?.setEnabled(enabled)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString().orEmpty()
        if (packageName.isBlank()) return

        if (packageName == this.packageName) {
            ownAppForeground = true
            bubble?.setVisible(false)
            return
        }

        if (picking && lastPackage != null && packageName != lastPackage) {
            // The frozen snapshot belongs to another app; do not inspect stale data.
            cancelPick()
            return
        }

        ownAppForeground = false
        lastPackage = packageName
        lastActivity = event.className?.toString()
        bubble?.setVisible(!picking)
    }

    override fun onInterrupt() = Unit

    fun startPick() {
        if (picking) return
        picker?.destroy()
        picker = null
        detailsHandled = false
        val snapshot = captureSnapshot()
        if (snapshot == null || snapshot.windows.isEmpty()) {
            toast("No accessible windows. Check screen content access.")
            bubble?.setVisible(true)
            return
        }
        currentSnapshot = snapshot
        picking = true
        bubble?.hide()
        picker = PickerOverlay(
            service = this,
            snapshot = snapshot,
            onCancel = ::cancelPick,
            onDetails = ::openDetails,
        ).also { it.show() }
        Log.d(TAG, "Picker shown: ${snapshot.windows.size} windows, ${snapshot.nodeCount} nodes")
    }

    fun setBubbleVisible(visible: Boolean) {
        bubble?.setVisible(visible && !picking)
    }

    fun refreshBubble() {
        bubble?.setVisible(!picking && !ownAppForeground)
    }

    private fun cancelPick() {
        picker?.destroy()
        picker = null
        currentSnapshot = null
        picking = false
        detailsHandled = false
        bubble?.setVisible(!ownAppForeground)
    }

    private fun openDetails(uid: Int) {
        if (!picking || detailsHandled) return
        val snapshot = currentSnapshot ?: return
        Log.i(TAG, "Details requested for node $uid")
        detailsHandled = true
        picker?.destroy()
        picker = null

        // Let WindowManager remove the overlay before taking a screenshot.
        Handler(Looper.getMainLooper()).postDelayed({
            captureScreenshot { path ->
                Log.i(TAG, "Screenshot path: $path")
                repository.setSnapshot(snapshot.withScreenshot(path), uid)
                currentSnapshot = null
                picking = false
                bubble?.setVisible(!ownAppForeground)
                Log.i(TAG, "Opening inspector activity")
                navigator.openInspector()
            }
        }, 180)
    }

    private fun captureSnapshot(): InspectionSnapshot? {
        return runCatching {
            val target = lastPackage
            val appInfo = target?.let { appInfoRepository.load(it) }
            SnapshotCapture.capture(
                service = this,
                foregroundPackage = target,
                activityClass = lastActivity,
                appInfo = appInfo,
                device = deviceInfoProvider.snapshot(),
            )
        }.onFailure {
            Log.e(TAG, "Snapshot capture failed", it)
        }.getOrNull()
    }

    private fun captureScreenshot(onDone: (String?) -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            onDone(null)
            return
        }
        val handler = Handler(Looper.getMainLooper())
        var finished = false
        val executor = Executor { command -> handler.post(command) }
        val finish: (String?) -> Unit = { path ->
            if (!finished) {
                finished = true
                handler.removeCallbacksAndMessages(null)
                onDone(path)
            }
        }
        handler.postDelayed({ finish(null) }, 2_000)
        try {
            takeScreenshot(
                Display.DEFAULT_DISPLAY,
                executor,
                object : TakeScreenshotCallback {
                    override fun onSuccess(result: ScreenshotResult) {
                        finish(saveScreenshot(result))
                    }

                    override fun onFailure(errorCode: Int) {
                        Log.w(TAG, "Screenshot failed: $errorCode")
                        finish(null)
                    }
                },
            )
        } catch (error: Exception) {
            Log.e(TAG, "takeScreenshot threw", error)
            finish(null)
        }
    }

    private fun saveScreenshot(result: ScreenshotResult): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        val buffer = result.hardwareBuffer
        return try {
            val bitmap = Bitmap.wrapHardwareBuffer(buffer, result.colorSpace)
                ?.copy(Bitmap.Config.ARGB_8888, false)
            if (bitmap == null) {
                null
            } else {
                val file = File(cacheDir, "inspection-${System.currentTimeMillis()}.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                bitmap.recycle()
                file.absolutePath
            }
        } catch (error: Exception) {
            Log.e(TAG, "Screenshot save failed", error)
            null
        } finally {
            buffer.close()
        }
    }

    override fun onDestroy() {
        Log.i(TAG, "Accessibility service destroyed")
        controller.detach(this)
        bubbleJob?.cancel()
        scope.cancel()
        bubble?.destroy()
        bubble = null
        picker?.destroy()
        picker = null
        super.onDestroy()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private companion object {
        const val TAG = "DevLens"
    }
}
