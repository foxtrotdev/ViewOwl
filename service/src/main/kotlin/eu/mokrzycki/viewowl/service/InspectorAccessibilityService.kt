package eu.mokrzycki.viewowl.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.ScreenshotResult
import android.accessibilityservice.AccessibilityService.TakeScreenshotCallback
import android.app.KeyguardManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import androidx.core.content.FileProvider
import eu.mokrzycki.viewowl.core.data.AppInfoRepository
import eu.mokrzycki.viewowl.core.data.DeviceInfoProvider
import eu.mokrzycki.viewowl.core.data.InspectionRepository
import eu.mokrzycki.viewowl.core.data.SettingsRepository
import eu.mokrzycki.viewowl.core.inspection.InspectionBundleExporter
import eu.mokrzycki.viewowl.core.inspection.SnapshotCapture
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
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
    private val handler = Handler(Looper.getMainLooper())
    private var bubbleJob: Job? = null
    private var captureExportJob: Job? = null
    private var bubble: BubbleController? = null
    private var overlay: InspectorOverlay? = null
    private var preparing = false
    private var liveCaptureInProgress = false
    private var pickToken = 0
    private var ownAppForeground = false
    private var lastPackage: String? = null
    private var lastActivity: String? = null
    private var lastWindowChangeAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.i(TAG, "Accessibility service connected")
        controller.attach(this)
        if (bubble == null) {
            bubble = BubbleController(this, settings) { startPick() }
        }
        // Do not flash the bubble over ViewOwl itself when the service reconnects.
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
        if (packageName.isBlank() || isTransientSystemWindow(packageName)) return

        if (packageName == this.packageName) {
            val className = event.className?.toString().orEmpty()
            // Our overlay window uses this package too; only real ViewOwl activities
            // should hide the bubble and count as "own app foreground".
            if (className in OWN_ACTIVITY_CLASSES) {
                ownAppForeground = true
                closeOverlay()
            }
            return
        }

        if (preparing && lastPackage != null && packageName != lastPackage) {
            pickToken++
            preparing = false
        }
        val targetChanged = lastPackage != null && packageName != lastPackage
        lastWindowChangeAt = SystemClock.uptimeMillis()
        ownAppForeground = false
        lastPackage = packageName
        lastActivity = event.className?.toString()
        if (overlay != null && targetChanged) closeOverlay() else refreshBubble()
    }

    override fun onInterrupt() = Unit

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (overlay != null || preparing) pickAgain() else bubble?.refresh()
    }

    fun startPick() {
        if (overlay != null || preparing || liveCaptureInProgress) return
        preparing = true
        ownAppForeground = false
        val token = ++pickToken
        bubble?.hide()
        // Let WindowManager render the bubble removal before capturing the frame.
        handler.postDelayed({
            if (token != pickToken || overlay != null) return@postDelayed
            val snapshot = captureSnapshot()
            if (snapshot == null || snapshot.windows.isEmpty()) {
                preparing = false
                toast("No accessible windows. Check screen content access.")
                refreshBubble()
                return@postDelayed
            }
            captureScreenshot { path ->
                if (token != pickToken) return@captureScreenshot
                preparing = false
                if (overlay != null) return@captureScreenshot
                showOverlay(snapshot.withScreenshot(path))
            }
        }, BUBBLE_SETTLE_MS)
    }

    fun setBubbleVisible(visible: Boolean) {
        bubble?.setVisible(visible && overlay == null && !preparing && !liveCaptureInProgress)
    }

    fun refreshBubble() {
        setBubbleVisible(!ownAppForeground)
    }

    suspend fun captureLive(): InspectionSnapshot {
        check(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) { "Live capture requires Android 11 or later." }
        check(!liveCaptureInProgress && !preparing && overlay == null) {
            "Close the ViewOwl preview and retry the live capture."
        }
        liveCaptureInProgress = true
        refreshBubble()
        try {
            // Samsung can expose the new view tree before the window transition has drawn its contents.
            val earliestCapture = SystemClock.uptimeMillis() + LIVE_WINDOW_SETTLE_MS
            do {
                val remaining = maxOf(earliestCapture, lastWindowChangeAt + LIVE_WINDOW_SETTLE_MS) -
                    SystemClock.uptimeMillis()
                if (remaining > 0) delay(remaining)
            } while (remaining > 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) clearCache()
            val window = liveWindow()
            val activity = lastActivity
            val windowChangeAt = lastWindowChangeAt
            val orientation = resources.configuration.orientation
            val snapshot = checkNotNull(captureSnapshot()) { "Could not read the screen's elements." }
            check(snapshot.targetPackage == window.second && snapshot.nodeCount > 0) {
                "Open an app with accessible screen elements and retry."
            }
            val path = checkNotNull(suspendCancellableCoroutine<String?> { continuation ->
                captureScreenshot { path ->
                    continuation.resume(path) { _, abandonedPath, _ ->
                        abandonedPath?.let { File(it).delete() }
                    }
                }
            }) { "Android did not make a screenshot available for this screen." }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    clearCache()
                } else {
                    delay(serviceInfo.notificationTimeout)
                }
                val current = captureSnapshot()
                check(liveWindow() == window && lastActivity == activity &&
                    lastWindowChangeAt == windowChangeAt && resources.configuration.orientation == orientation &&
                    current != null && snapshot.matchesScreen(current)
                ) { "The screen changed during capture. Retry on the current screen." }
                return snapshot.withScreenshot(path)
            } catch (error: Exception) {
                File(path).delete()
                throw error
            }
        } finally {
            liveCaptureInProgress = false
            refreshBubble()
        }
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
            onShareScreenshot = {
                val chooser = runCatching { createScreenshotChooser(snapshot) }
                    .onFailure {
                        Log.e(TAG, "Could not prepare screenshot PNG", it)
                        toast("Could not prepare screenshot PNG")
                    }
                    .getOrNull()
                if (chooser != null) startExternal(chooser, "No sharing app available")
            },
            onShareCapture = { uid -> shareCapture(snapshot, uid) },
            onOpenAppInfo = ::openAppInfo,
            onUninstall = ::uninstall,
            onOpenPlayStore = { packageName ->
                val market = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=$packageName"),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (!startExternal(market, "Cannot open Play Store", quiet = true)) {
                    val web = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=$packageName"),
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startExternal(web, "Cannot open Play Store")
                }
            },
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
        overlay?.destroy()
        overlay = null
        refreshBubble()
    }

    private fun pickAgain() {
        overlay?.destroy()
        overlay = null
        preparing = true
        val token = ++pickToken
        handler.postDelayed({
            if (token != pickToken) return@postDelayed
            preparing = false
            if (!ownAppForeground) startPick()
        }, 220)
    }

    private fun copyJson(json: String) {
        val clipboard = getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(ClipData.newPlainText("ViewOwl JSON", json))
        Log.i(TAG, "JSON copied: ${json.length} chars")
        toast("JSON copied")
    }

    private fun shareJson(json: String) {
        Log.i(TAG, "Sharing JSON as file: ${json.length} chars")
        val file = File(cacheDir, "viewowl-report.json")
        val chooser = runCatching {
            file.writeText(json, Charsets.UTF_8)
            createExportChooser(file, "application/json", "Share ViewOwl report", "ViewOwl inspection",
                "ViewOwl inspection report (JSON attached).")
        }.onFailure {
            Log.e(TAG, "Could not prepare JSON file", it)
            toast("Could not prepare JSON file")
        }.getOrNull() ?: return
        startExternal(chooser, "No sharing app available")
    }

    private fun shareCapture(snapshot: InspectionSnapshot, selectedUid: Int?) {
        val source = overlay ?: return
        if (captureExportJob?.isActive == true) return
        captureExportJob = scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val file = InspectionBundleExporter.export(cacheDir, snapshot, selectedUid)
                    createExportChooser(file, "application/zip", "Share ViewOwl capture", "ViewOwl capture")
                }
            }
            if (overlay !== source) return@launch
            val chooser = result.onFailure {
                Log.e(TAG, "Could not prepare capture ZIP", it)
                toast("Could not prepare capture ZIP")
            }.getOrNull() ?: return@launch
            startExternal(chooser, "No sharing app available")
        }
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
    private fun startExternal(intent: Intent, failureMessage: String, quiet: Boolean = false): Boolean {
        val source = overlay
        val started = runCatching { startActivity(intent) }
            .onSuccess { Log.i(TAG, "External activity started: ${intent.action}") }
            .onFailure {
                Log.e(TAG, "External activity failed", it)
                if (!quiet) toast(failureMessage)
            }
            .isSuccess
        if (!started) return false
        handler.postDelayed({
            if (source != null && overlay === source) closeOverlay()
        }, 300)
        return true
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
                        if (finished) result.hardwareBuffer.close() else finish(saveScreenshot(result))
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

    override fun onDestroy() {
        Log.i(TAG, "Accessibility service destroyed")
        pickToken++
        handler.removeCallbacksAndMessages(null)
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
        const val BUBBLE_SETTLE_MS = 160L
        const val LIVE_WINDOW_SETTLE_MS = 450L
        val OWN_ACTIVITY_CLASSES = setOf(
            "eu.mokrzycki.viewowl.MainActivity",
            "eu.mokrzycki.viewowl.InspectorActivity",
        )
    }
}

private const val TAG = "ViewOwl"

private fun Context.saveScreenshot(result: ScreenshotResult): String? {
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

private fun AccessibilityService.liveWindow(): Pair<Int, String> {
    check(getSystemService(KeyguardManager::class.java)?.isKeyguardLocked == false &&
        getSystemService(PowerManager::class.java)?.isInteractive == true
    ) { "Unlock the phone and open the screen you want to inspect." }
    val root = checkNotNull(rootInActiveWindow) { "No accessible app window is active." }
    val target = checkNotNull(root.packageName?.toString()) { "No accessible app window is active." }
    check(target != packageName && target != "com.android.systemui") {
        "Open the app you want to inspect and retry."
    }
    return root.windowId to target
}

private fun Context.createScreenshotChooser(snapshot: InspectionSnapshot): Intent {
    val sourcePath = checkNotNull(snapshot.screenshotPath) { "No screenshot available" }
    val file = File(cacheDir, "viewowl-screenshot.png")
    File(sourcePath).copyTo(file, overwrite = true)
    return createExportChooser(
        file,
        "image/png",
        "Share ViewOwl screenshot",
        "ViewOwl screenshot",
        "ViewOwl screenshot (PNG attached).",
    )
}

private fun Context.createExportChooser(
    file: File,
    mimeType: String,
    title: String,
    subject: String,
    message: String? = null,
): Intent {
    val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_SUBJECT, subject)
        message?.let { putExtra(Intent.EXTRA_TEXT, it) }
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newUri(contentResolver, subject, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    return Intent.createChooser(send, title).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}
