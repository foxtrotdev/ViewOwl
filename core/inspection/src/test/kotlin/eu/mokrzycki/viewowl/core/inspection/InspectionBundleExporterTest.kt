package eu.mokrzycki.viewowl.core.inspection

import eu.mokrzycki.viewowl.core.model.DeviceInfo
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.util.Base64
import java.util.zip.ZipFile

class InspectionBundleExporterTest {
    @get:Rule
    val temporary = TemporaryFolder()

    private val png = Base64.getDecoder().decode(
        "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jN1sAAAAASUVORK5CYII=",
    )

    @Test
    fun `stores the report and exact PNG together with a relative screenshot name`() {
        val source = temporary.newFile("local-preview.png")
        source.writeBytes(png)
        val snapshot = snapshot().withScreenshot(source.absolutePath)

        val result = InspectionBundleExporter.export(temporary.root, snapshot, selectedUid = 17)

        ZipFile(result).use { archive ->
            val report = archive.readReport()
            val image = archive.getInputStream(archive.getEntry("screenshot.png")).use { it.readBytes() }
            assertEquals("ViewOwl", report.getString("tool"))
            assertEquals(1, report.getInt("schema"))
            assertEquals(17, report.getInt("selectedUid"))
            assertEquals("screenshot.png", report.getString("screenshotPath"))
            assertArrayEquals(png, image)
        }
    }

    @Test
    fun `replacing an export without an image removes the previous image`() {
        val source = temporary.newFile("local-preview.png").apply { writeBytes(png) }
        val first = InspectionBundleExporter.export(temporary.root, snapshot().withScreenshot(source.path), null)
        val newer = snapshot().copy(capturedAt = 2L)

        val second = InspectionBundleExporter.export(temporary.root, newer, null)

        assertEquals(first, second)
        ZipFile(second).use { archive ->
            val report = archive.readReport()
            assertEquals(2L, report.getLong("capturedAt"))
            assertTrue(report.has("screenshotPath"))
            assertTrue(report.isNull("screenshotPath"))
            assertNull(archive.getEntry("screenshot.png"))
        }
    }

    private fun ZipFile.readReport(): JSONObject =
        getInputStream(getEntry("report.json")).bufferedReader(Charsets.UTF_8).use { JSONObject(it.readText()) }

    private fun snapshot() = InspectionSnapshot(
        capturedAt = 1L,
        targetPackage = "com.example.settings",
        activityClass = null,
        appInfo = null,
        windows = emptyList(),
        device = DeviceInfo("Test", "Test", "Test", "16", 36, 1f, 1, 1, "en-US"),
    )
}
