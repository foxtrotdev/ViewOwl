package com.pc.devlens.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.ScreenshotResult
import android.accessibilityservice.AccessibilityService.TakeScreenshotCallback
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.pc.devlens.core.data.AppInfoRepository
import com.pc.devlens.core.data.DeviceInfoProvider
import com.pc.devlens.core.data.InspectionRepository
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
    @Inject lateinit var appInfoRepository: AppInfoRepository
    @Inject lateinit var deviceInfoProvider: DeviceInfoProvider

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var bubbleJob: Job? = null
    private var bubble: BubbleController? = null
    private var overlay: InspectorOverlay? = null
    private var preparing = false
    private var pickToken = 0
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
        // Do not flash the bubble over DevLens itself when the service reconnects.
        val activePackage = rootInActiveWindow?.packageName?.toString()
        ownAppForeground = activePackage == packageName
        bubble?.setVisible(activePackage != null && !ownAppForeground)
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
            val className = event.className?.toString().orEmpty()
            // Our overlay window uses this package too; only real DevLens activities
            // should hide the bubble and count as "own app foreground".
            if (overlay == null && className in OWN_ACTIVITY_CLASSES) {
                ownAppForeground = true
                bubble?.setVisible(false)
            }
            return
        }

        if (preparing && lastPackage != null && packageName != lastPackage) {
            pickToken++
            preparing = false
        }
        if (overlay != null && lastPackage != null && packageName != lastPackage) {
            closeOverlay()
            return
        }

        ownAppForeground = false
        lastPackage = packageName
        lastActivity = event.className?.toString()
        bubble?.setVisible(overlay == null && !preparing)
    }

    override fun onInterrupt() = Unit

    fun startPick() {
        if (overlay != null || preparing) return
        preparing = true
        ownAppForeground = false
        val token = ++pickToken
        bubble?.hide()
        val snapshot = captureSnapshot()
        if (snapshot == null || snapshot.windows.isEmpty()) {
            preparing = false
            toast("No accessible windows. Check screen content access.")
            bubble?.setVisible(true)
            return
        }

        // Let WindowManager render the bubble removal before capturing the frame.
        Handler(Looper.getMainLooper()).postDelayed({
            if (token != pickToken || overlay != null) {
                preparing = false
                return@postDelayed
            }
            captureScreenshot { path ->
                if (token != pickToken) return@captureScreenshot
                preparing = false
                if (overlay != null) return@captureScreenshot
                showOverlay(snapshot.withScreenshot(path))
            }
        }, 160)
    }

    fun setBubbleVisible(visible: Boolean) {
        bubble?.setVisible(visible && overlay == null && !preparing)
    }

    fun refreshBubble() {
        bubble?.setVisible(overlay == null && !preparing && !ownAppForeground)
    }

    private fun showOverlay(snapshot: InspectionSnapshot) {
        ownAppForeground = false
        val instance = InspectorOverlay(
            service = this,
            snapshot = snapshot,
            onClose = ::closeOverlay,
            onPickAgain = ::pickAgain,
            onSelected = { uid -> repository.select(uid) },
            onCopyJson = ::copyJson,
            onShareJson = ::shareJson,
            onOpenAppInfo = ::openAppInfo,
            onUninstall = ::uninstall,
        )
        overlay = instance
        instance.show()
        repository.setSnapshot(snapshot)
        Log.i(
            TAG,
            "Inspector overlay shown: ${snapshot.nodeCount} nodes from " +
                snapshot.windows.joinToString { "${it.typeName}/${it.root?.packageName}" },
        )
    }

    private fun closeOverlay() {
        pickToken++
        preparing = false
        ownAppForeground = false
        overlay?.destroy()
        overlay = null
        bubble?.setVisible(true)
    }

    private fun pickAgain() {
        overlay?.destroy()
        overlay = null
        pickToken++
        Handler(Looper.getMainLooper()).postDelayed({ startPick() }, 220)
    }

    private fun copyJson(json: String) {
        val clipboard = getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(ClipData.newPlainText("DevLens JSON", json))
        Log.i(TAG, "JSON copied: ${json.length} chars")
        toast("JSON copied")
    }

    private fun shareJson(json: String) {
        Log.i(TAG, "Sharing JSON as file: ${json.length} chars")
        val file = File(cacheDir, "devlens-report.json")
        val uri = runCatching {
            file.writeText(json, Charsets.UTF_8)
            FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        }.onFailure {
            Log.e(TAG, "Could not prepare JSON file", it)
            toast("Could not prepare JSON file")
        }.getOrNull() ?: return

        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, "DevLens inspection")
            putExtra(Intent.EXTRA_TEXT, "DevLens inspection report (JSON attached).")
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newUri(contentResolver, "DevLens report", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, "Share DevLens report").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startExternal(chooser, "No sharing app available")
    }

    private fun openAppInfo(packageName: String) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:$packageName"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startExternal(intent, "Cannot open app info")
    }

    private fun uninstall(packageName: String) {
        val intent = Intent(
            Intent.ACTION_DELETE,
            Uri.parse("package:$packageName"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startExternal(intent, "Cannot open uninstall dialog")
    }

    /**
     * Start first, then release the overlay so the new screen is not covered.
     * Starting while the accessibility overlay is visible is more reliable than
     * starting from a background service after the overlay is gone.
     */
    private fun startExternal(intent: Intent, failureMessage: String) {
        val started = runCatching { startActivity(intent) }
            .onSuccess { Log.i(TAG, "External activity started: ${intent.action}") }
            .onFailure {
                Log.e(TAG, "External activity failed", it)
                toast(failureMessage)
            }
            .isSuccess
        if (!started) return
        Handler(Looper.getMainLooper()).postDelayed({
            overlay?.destroy()
            overlay = null
            pickToken++
            preparing = false
            bubble?.setVisible(!ownAppForeground)
        }, 300)
    }

    private fun captureSnapshot(): InspectionSnapshot? {
        return runCatching {
            val snapshot = SnapshotCapture.capture(
                service = this,
                foregroundPackage = lastPackage,
                activityClass = lastActivity,
                appInfo = null,
                device = deviceInfoProvider.snapshot(),
            )
            val target = snapshot.targetPackage
            val appInfo = target?.let { appInfoRepository.load(it) }
            snapshot.copy(
                appInfo = appInfo,
                activityClass = if (target == lastPackage) lastActivity else null,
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
        overlay?.destroy()
        overlay = null
        super.onDestroy()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private companion object {
        const val TAG = "DevLens"
        val OWN_ACTIVITY_CLASSES = setOf(
            "com.pc.devlens.MainActivity",
            "com.pc.devlens.InspectorActivity",
        )
    }
}
