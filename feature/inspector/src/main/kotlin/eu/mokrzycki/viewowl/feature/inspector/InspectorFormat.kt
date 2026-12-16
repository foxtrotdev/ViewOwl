package eu.mokrzycki.viewowl.feature.inspector

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.core.model.IntRect
import eu.mokrzycki.viewowl.core.model.LintEngine
import eu.mokrzycki.viewowl.core.model.pixelsToDp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal fun IntRect.toReadable(): String = "L $left  T $top  R $right  B $bottom"

internal fun dp(value: Int, density: Float): String =
    "%.1f dp".format(Locale.ROOT, pixelsToDp(value, density))

internal fun formatTimestamp(timestamp: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(timestamp))

internal fun formatTime(timestamp: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))

internal object CopyFeedback {
    var listener: (() -> Unit)? = null
}

internal fun copyText(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java)
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    val listener = CopyFeedback.listener
    if (listener != null) {
        listener()
    } else {
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }
}

internal fun appVersionSummary(snapshot: InspectionSnapshot): String {
    val app = snapshot.appInfo ?: return "—"
    return "${app.versionName ?: "—"} (${app.versionCode})"
}

internal fun deviceSummary(snapshot: InspectionSnapshot): String {
    val device = snapshot.device
    return "${device.manufacturer} ${device.model} · Android ${device.androidRelease} " +
        "(API ${device.sdkInt}) · ${device.widthPx} x ${device.heightPx} px · " +
        "${device.density}x · ${device.locale}"
}

internal fun bugReportSummary(snapshot: InspectionSnapshot): String {
    val app = snapshot.appInfo
    val packageName = app?.packageName ?: snapshot.targetPackage ?: "—"
    val label = app?.label ?: snapshot.targetPackage ?: "Unknown app"
    val device = snapshot.device
    return buildString {
        appendLine("App: $label ($packageName)")
        appendLine("Version: ${appVersionSummary(snapshot)}")
        if (app != null) {
            appendLine("SDK: minSdk ${app.minSdk} · targetSdk ${app.targetSdk}")
            appendLine("Installed: ${formatTimestamp(app.firstInstallTime)}")
            appendLine("Updated: ${formatTimestamp(app.lastUpdateTime)}")
            appendLine("Installer: ${app.installer ?: "—"}")
        }
        appendLine("Activity: ${snapshot.activityClass ?: "—"}")
        appendLine("Device: ${device.manufacturer} ${device.model} · Android ${device.androidRelease} (API ${device.sdkInt})")
        appendLine("Screen: ${device.widthPx} x ${device.heightPx} px · ${device.density}x · ${device.locale}")
        appendLine("Captured: ${formatTimestamp(snapshot.capturedAt)}")
        append("Nodes: ${snapshot.nodeCount} · Windows: ${snapshot.windows.size}")
    }
}

internal fun environmentSummary(snapshot: InspectionSnapshot): String {
    val device = snapshot.device
    val fontScale = String.format(Locale.ROOT, "%.2f", device.fontScale)
    return buildString {
        append(deviceSummary(snapshot))
        appendLine()
        append("Font scale ${fontScale}x · ${if (device.darkMode) "dark mode" else "light mode"} · ")
        append(if (device.rtl) "RTL" else "LTR")
    }
}

internal fun lintSummary(snapshot: InspectionSnapshot): String {
    val report = LintEngine.analyze(snapshot)
    return buildString {
        appendLine(
            "ViewOwl lint: ${report.errorCount} errors, ${report.warningCount} warnings, " +
                "${report.infoCount} info (${report.nodeCount} nodes)",
        )
        if (report.issues.isEmpty()) {
            append("No obvious issues found.")
        } else {
            report.issues.forEach { issue ->
                appendLine("- [${issue.severity.name}] ${issue.title}: ${issue.detail}")
            }
        }
    }.trimEnd()
}
