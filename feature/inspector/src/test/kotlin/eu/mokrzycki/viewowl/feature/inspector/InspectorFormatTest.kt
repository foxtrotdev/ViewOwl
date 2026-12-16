package eu.mokrzycki.viewowl.feature.inspector

import eu.mokrzycki.viewowl.core.model.AppInfo
import eu.mokrzycki.viewowl.core.model.DeviceInfo
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InspectorFormatTest {
    @Test
    fun `dp keeps a dot as the decimal separator regardless of the phone language`() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("pl-PL"))
            assertEquals("53.3 dp", dp(140, 2.625f))
            assertEquals("0.0 dp", dp(0, 2.625f))
        } finally {
            Locale.setDefault(previous)
        }
    }

    @Test
    fun `tester summaries include version device and issue summary fields`() {
        val snapshot = InspectionSnapshot(
            capturedAt = 0L,
            targetPackage = "com.example.app",
            activityClass = "com.example.app.MainActivity",
            appInfo = AppInfo(
                packageName = "com.example.app",
                label = "Example",
                versionName = "1.2.3",
                versionCode = 42L,
                minSdk = 26,
                targetSdk = 36,
                firstInstallTime = 0L,
                lastUpdateTime = 0L,
                installer = "com.android.vending",
                permissions = emptyList(),
            ),
            windows = emptyList(),
            device = DeviceInfo("Google", "google", "Pixel", "16", 36, 2.625f, 1080, 2400, "en"),
        )
        assertEquals("1.2.3 (42)", appVersionSummary(snapshot))
        assertEquals(
            "Google Pixel · Android 16 (API 36) · 1080 x 2400 px · 2.625x · en",
            deviceSummary(snapshot),
        )
        val report = bugReportSummary(snapshot)
        assertTrue(report.contains("App: Example (com.example.app)"))
        assertTrue(report.contains("Version: 1.2.3 (42)"))
        assertTrue(report.contains("SDK: minSdk 26 · targetSdk 36"))
        assertTrue(report.contains("Installer: com.android.vending"))
        assertTrue(report.contains("Activity: com.example.app.MainActivity"))
        assertTrue(report.contains("Nodes: 0 · Windows: 0"))
    }

    @Test
    fun `environment summary includes font scale dark mode and rtl`() {
        val snapshot = baseSnapshot().copy(
            device = DeviceInfo(
                "Google", "google", "Pixel", "16", 36, 2.625f, 1080, 2400, "en",
                fontScale = 1.3f, darkMode = true, rtl = true,
            ),
        )
        val summary = environmentSummary(snapshot)
        assertTrue(summary.contains("Google Pixel · Android 16 (API 36)"))
        assertTrue(summary.contains("Font scale 1.30x · dark mode · RTL"))
    }

    @Test
    fun `lint summary lists issues for clipboard`() {
        val snapshot = baseSnapshot().copy(
            windows = listOf(
                eu.mokrzycki.viewowl.core.model.WindowSnapshot(
                    index = 0,
                    id = 1,
                    type = eu.mokrzycki.viewowl.core.model.WindowType.APPLICATION,
                    typeName = "application",
                    layer = 1,
                    active = true,
                    focused = true,
                    accessibilityFocused = true,
                    bounds = eu.mokrzycki.viewowl.core.model.IntRect(0, 0, 1080, 2400),
                    title = "Test",
                    root = null,
                ),
            ),
        )
        val summary = lintSummary(snapshot)
        assertTrue(summary.startsWith("ViewOwl lint: 0 errors, 0 warnings, 0 info (0 nodes)"))
        assertTrue(summary.contains("No obvious issues found."))
    }

    private fun baseSnapshot(): InspectionSnapshot = InspectionSnapshot(
        capturedAt = 0L,
        targetPackage = "com.example.app",
        activityClass = "com.example.app.MainActivity",
        appInfo = AppInfo(
            packageName = "com.example.app",
            label = "Example",
            versionName = "1.2.3",
            versionCode = 42L,
            minSdk = 26,
            targetSdk = 36,
            firstInstallTime = 0L,
            lastUpdateTime = 0L,
            installer = "com.android.vending",
            permissions = emptyList(),
        ),
        windows = emptyList(),
        device = DeviceInfo("Google", "google", "Pixel", "16", 36, 2.625f, 1080, 2400, "en"),
    )
}
