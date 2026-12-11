package eu.mokrzycki.viewowl.debug

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import eu.mokrzycki.viewowl.core.inspection.InspectionBundleExporter
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.service.AccessibilityInspectorController
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

@AndroidEntryPoint
class LiveCaptureReceiver : BroadcastReceiver() {
    @Inject lateinit var controller: AccessibilityInspectorController

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_CAPTURE_LIVE || !isOrderedBroadcast) return
        val reply = goAsync()
        CoroutineScope(Dispatchers.Main.immediate).launch {
            var captured: InspectionSnapshot? = null
            try {
                withTimeout(5_000) { captured = controller.captureLive() }
                val snapshot = checkNotNull(captured)
                reply.resultData = withContext(Dispatchers.IO) {
                    val directory = File(context.cacheDir, "viewowl-live").apply { mkdirs() }
                    val expired = System.currentTimeMillis() - CACHE_TIMEOUT_MS
                    directory.listFiles()?.filter { it.lastModified() < expired }?.forEach { it.delete() }
                    val name = "live-${UUID.randomUUID().toString().replace("-", "")}.zip"
                    InspectionBundleExporter.export(directory, snapshot, selectedUid = null, fileName = name).name
                }
                reply.resultCode = Activity.RESULT_OK
            } catch (error: IllegalStateException) {
                reply.resultCode = Activity.RESULT_CANCELED
                reply.resultData = error.message
            } catch (error: Exception) {
                reply.resultCode = Activity.RESULT_CANCELED
                reply.resultData = "ViewOwl could not finish the live capture. Retry."
                Log.w("ViewOwl", "Live capture failed", error)
            } finally {
                captured?.screenshotPath?.let { File(it).delete() }
                reply.finish()
            }
        }
    }

    private companion object {
        const val ACTION_CAPTURE_LIVE = "eu.mokrzycki.viewowl.DEBUG_CAPTURE_LIVE"
        const val CACHE_TIMEOUT_MS = 300_000L
    }
}
