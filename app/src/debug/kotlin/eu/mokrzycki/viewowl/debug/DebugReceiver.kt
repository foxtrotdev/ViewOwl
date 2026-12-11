package eu.mokrzycki.viewowl.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import eu.mokrzycki.viewowl.InspectorActivity
import eu.mokrzycki.viewowl.core.data.AccessibilityContract
import eu.mokrzycki.viewowl.core.data.InspectorController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DebugReceiver : BroadcastReceiver() {

    @Inject lateinit var controller: InspectorController

    override fun onReceive(context: Context, intent: Intent) {
        Log.i("ViewOwl", "DebugReceiver action=${intent.action}")
        when (intent.action) {
            AccessibilityContract.ACTION_DEBUG_PICK,
            AccessibilityContract.ACTION_DEBUG_CAPTURE,
            -> {
                pick(context)
            }

            AccessibilityContract.ACTION_DEBUG_OPEN_REPORT -> {
                val open = Intent(context, InspectorActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                runCatching { context.startActivity(open) }
                    .onFailure { Toast.makeText(context, "Cannot open report", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    private fun pick(context: Context) {
        Log.i("ViewOwl", "DebugReceiver connected=${controller.connected.value}")
        if (!controller.connected.value) {
            Toast.makeText(context, "ViewOwl service is not connected", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "ViewOwl debug pick", Toast.LENGTH_SHORT).show()
            controller.startPick()
        }
    }
}
