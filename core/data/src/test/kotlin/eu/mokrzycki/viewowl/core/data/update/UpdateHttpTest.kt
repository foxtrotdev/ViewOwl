package eu.mokrzycki.viewowl.core.data.update

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UpdateHttpTest {
    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun http() = UpdateHttp(setOf(server.hostName), setOf("http"))

    @Test
    fun `reads the body of a successful response`() {
        server.enqueue(MockResponse().setBody("""{"ok":true}"""))

        assertEquals("""{"ok":true}""", http().readText(server.url("/releases/latest").toString()))
    }

    @Test
    fun `404 explains that no release exists`() {
        server.enqueue(MockResponse().setResponseCode(404))

        val error = assertThrows(UpdateException::class.java) {
            http().readText(server.url("/releases/latest").toString())
        }
        assertEquals("No releases published yet", error.message)
    }

    @Test
    fun `403 explains the rate limit`() {
        server.enqueue(MockResponse().setResponseCode(403))

        val error = assertThrows(UpdateException::class.java) {
            http().readText(server.url("/releases/latest").toString())
        }
        assertEquals("GitHub rate limit — try again later", error.message)
    }

    @Test
    fun `rejects a host outside the allowlist`() {
        val error = assertThrows(UpdateException::class.java) {
            UpdateHttp(setOf("api.github.com")).readText(server.url("/releases/latest").toString())
        }
        assertTrue(error.message.orEmpty().startsWith("Unexpected address"))
    }

    @Test
    fun `allowlist accepts GitHub https and nothing else`() {
        val http = UpdateHttp()

        assertTrue(http.isAllowed("https://api.github.com/repos/x/y/releases/latest"))
        assertTrue(http.isAllowed("https://github.com/x/y/releases/download/v1/app.apk"))
        assertFalse(http.isAllowed("http://api.github.com/repos/x/y"))
        assertFalse(http.isAllowed("https://example.com/app.apk"))
        assertFalse(http.isAllowed("not a url"))
    }
}
