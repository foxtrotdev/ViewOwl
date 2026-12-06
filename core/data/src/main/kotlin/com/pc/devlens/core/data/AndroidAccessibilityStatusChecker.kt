package com.pc.devlens.core.data

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidAccessibilityStatusChecker @Inject constructor(
    @ApplicationContext private val context: Context,
) : AccessibilityStatusChecker {
    override fun isEnabled(): Boolean {
        val enabled = Settings.Secure.getInt(
            context.contentResolver,
            Settings.Secure.ACCESSIBILITY_ENABLED,
            0,
        ) == 1
        if (!enabled) return false

        val expected = ComponentName(context.packageName, AccessibilityContract.SERVICE_CLASS)
        val flat = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ).orEmpty()

        return flat.split(':').any { entry ->
            entry.equals(expected.flattenToString(), ignoreCase = true) ||
                entry.equals(expected.flattenToShortString(), ignoreCase = true) ||
                entry.endsWith("/${AccessibilityContract.SERVICE_CLASS}", ignoreCase = true) ||
                entry.contains(AccessibilityContract.SERVICE_CLASS, ignoreCase = true)
        }
    }
}
