package eu.mokrzycki.viewowl.core.data.update

import java.io.File
import java.nio.file.Files
import java.security.MessageDigest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UpdateDownloaderTest {
    private lateinit var server: MockWebServer
    private lateinit var directory: File

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        directory = Files.createTempDirectory("viewowl-update").toFile()
    }

    @After
    fun tearDown() {
        server.shutdown()
        directory.deleteRecursively()
    }

    private fun downloader() = UpdateDownloader(UpdateHttp(setOf(server.hostName), setOf("http")))

    private fun sha256(text: String): String =
        MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
            .joinToString("") { "%02x".format(it.toInt() and 0xFF) }

    @Test
    fun `stores the file when the checksum matches and reports progress`() {
        val body = "apk-bytes"
        server.enqueue(MockResponse().setBody(body))
        val partial = File(directory, "app.apk.part")
        var lastProgress = 0f

        downloader().download(
            server.url("/app.apk").toString(),
            partial,
            sha256(body),
            body.length.toLong(),
        ) { lastProgress = it }

        assertEquals(body, partial.readText())
        assertTrue("progress should move", lastProgress > 0f)
        assertTrue("progress stays below done", lastProgress < 1f)
    }

    @Test
    fun `discards the file when the checksum does not match`() {
        server.enqueue(MockResponse().setBody("tampered"))
        val partial = File(directory, "app.apk.part")

        val error = assertThrows(UpdateException::class.java) {
            downloader().download(server.url("/app.apk").toString(), partial, sha256("expected"), 8) {}
        }

        assertEquals("Checksum mismatch — download discarded", error.message)
        assertFalse(partial.exists())
    }

    @Test
    fun `reports an http error and leaves no file`() {
        server.enqueue(MockResponse().setResponseCode(500))
        val partial = File(directory, "app.apk.part")

        val error = assertThrows(UpdateException::class.java) {
            downloader().download(server.url("/app.apk").toString(), partial, sha256("x"), 1) {}
        }

        assertEquals("Download failed: HTTP 500", error.message)
        assertFalse(partial.exists())
    }
}
