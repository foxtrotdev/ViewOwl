package eu.mokrzycki.viewowl.service

/**
 * System overlays such as the clipboard preview or volume panel emit window
 * events from their own package. They must not be treated as a target-app change,
 * otherwise copying text would dismiss the inspector overlay.
 */
internal fun isTransientSystemWindow(packageName: String): Boolean =
    packageName == "com.android.systemui" || packageName == "android"
