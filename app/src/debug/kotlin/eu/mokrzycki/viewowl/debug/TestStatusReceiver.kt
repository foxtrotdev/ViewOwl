package eu.mokrzycki.viewowl.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/**
 * Debug-only signal that an automated run on the phone has finished, so the
 * owner knows the device is free. The same message is throttled to one toast
 * every ten seconds.
 *
 * adb shell "am broadcast -n eu.mokrzycki.viewowl.debug/eu.mokrzycki.viewowl.debug.TestStatusReceiver \
 *   -a eu.mokrzycki.viewowl.DEBUG_STATUS --es message 'Tests finished — the phone is free to use'"
 *
 * Send it while ViewOwl is in the foreground: One UI drops broadcasts aimed at
 * a manifest receiver in a background app.
 */
class TestStatusReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_STATUS) return
        val message = intent.getStringExtra(EXTRA_MESSAGE)?.takeIf { it.isNotBlank() } ?: DEFAULT_MESSAGE
        if (!shouldDeliver(context, message)) return
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    private fun shouldDeliver(context: Context, message: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val lastAt = prefs.getLong(KEY_LAST_AT, 0L)
        val lastMessage = prefs.getString(KEY_LAST_MESSAGE, null)
        if (lastMessage == message && now - lastAt < THROTTLE_MS) return false
        prefs.edit().putLong(KEY_LAST_AT, now).putString(KEY_LAST_MESSAGE, message).apply()
        return true
    }

    private companion object {
        const val ACTION_STATUS = "eu.mokrzycki.viewowl.DEBUG_STATUS"
        const val EXTRA_MESSAGE = "message"
        const val DEFAULT_MESSAGE = "Tests finished — the phone is free to use"
        const val PREFS = "debug-status"
        const val KEY_LAST_AT = "last-at"
        const val KEY_LAST_MESSAGE = "last-message"
        const val THROTTLE_MS = 10_000L
    }
}
