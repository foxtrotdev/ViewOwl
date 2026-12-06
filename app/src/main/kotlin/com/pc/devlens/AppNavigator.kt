package com.pc.devlens

import android.content.Context
import android.content.Intent
import android.util.Log
import com.pc.devlens.core.data.InspectorNavigator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppNavigator @Inject constructor(
    @ApplicationContext private val context: Context,
) : InspectorNavigator {
    override fun openInspector() {
        val intent = Intent(context, InspectorActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
        }
        try {
            context.startActivity(intent)
            Log.i("DevLens", "InspectorActivity start requested")
        } catch (error: Exception) {
            Log.e("DevLens", "Could not open InspectorActivity", error)
        }
    }
}
