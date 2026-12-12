package eu.mokrzycki.viewowl.feature.inspector

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import eu.mokrzycki.viewowl.core.model.IntRect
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

internal fun copyText(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java)
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
