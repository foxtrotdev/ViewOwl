package eu.mokrzycki.viewowl.core.inspection

import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object InspectionBundleExporter {
    const val FILE_NAME = "viewowl-capture.zip"
    private const val REPORT_NAME = "report.json"
    private const val SCREENSHOT_NAME = "screenshot.png"

    fun export(
        cacheDirectory: File,
        snapshot: InspectionSnapshot,
        selectedUid: Int?,
        fileName: String = FILE_NAME,
    ): File {
        val screenshot = snapshot.screenshotPath?.let(::File)?.takeIf(File::isFile)
        val report = InspectionJsonExporter.export(
            snapshot.withScreenshot(SCREENSHOT_NAME.takeIf { screenshot != null }),
            selectedUid,
        )
        val output = File(cacheDirectory, fileName)
        val temporary = File.createTempFile("viewowl-capture-", ".zip", cacheDirectory)
        try {
            ZipOutputStream(temporary.outputStream().buffered()).use { archive ->
                archive.putNextEntry(ZipEntry(REPORT_NAME))
                archive.write(report.toByteArray(Charsets.UTF_8))
                archive.closeEntry()
                if (screenshot != null) writeScreenshot(archive, screenshot)
            }
            if (!temporary.renameTo(output)) throw IOException("Could not save capture ZIP")
            return output
        } finally {
            temporary.delete()
        }
    }

    private fun writeScreenshot(archive: ZipOutputStream, screenshot: File) {
        archive.putNextEntry(ZipEntry(SCREENSHOT_NAME))
        screenshot.inputStream().buffered().use { it.copyTo(archive) }
        archive.closeEntry()
    }
}
