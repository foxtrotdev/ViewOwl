package eu.mokrzycki.viewowl.core.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseCatalogTest {
    @Test
    fun `reads the tag, apk, checksums, notes and size`() {
        val result = ReleaseCatalog.parse(
            """
            {
              "tag_name": "v1.5.1",
              "body": "  Fixes\n  ",
              "assets": [
                {"name": "viewowl-1.5.1.apk", "browser_download_url": "https://github.com/x/app.apk", "size": 7575350},
                {"name": "SHA256SUMS", "browser_download_url": "https://github.com/x/SHA256SUMS", "size": 84}
              ]
            }
            """.trimIndent(),
        )

        val release = (result as CatalogResult.Ok).release
        assertEquals("v1.5.1", release.tag)
        assertEquals("viewowl-1.5.1.apk", release.apkName)
        assertEquals("https://github.com/x/app.apk", release.apkUrl)
        assertEquals("https://github.com/x/SHA256SUMS", release.checksumsUrl)
        assertEquals("Fixes", release.notes)
        assertEquals(7575350L, release.sizeBytes)
    }

    @Test
    fun `a release without an apk is invalid`() {
        val result = ReleaseCatalog.parse(
            """{"tag_name":"v1.5.1","assets":[{"name":"SHA256SUMS","browser_download_url":"https://github.com/x/S"}]}""",
        )

        assertEquals(CatalogResult.Invalid("Release has no APK asset"), result)
    }

    @Test
    fun `checksums are optional`() {
        val result = ReleaseCatalog.parse(
            """{"tag_name":"v1.5.1","assets":[{"name":"app.apk","browser_download_url":"https://github.com/x/app.apk","size":10}]}""",
        )

        val release = (result as CatalogResult.Ok).release
        assertNull(release.checksumsUrl)
    }

    @Test
    fun `broken json is invalid without throwing`() {
        val result = ReleaseCatalog.parse("not json")

        assertTrue(result is CatalogResult.Invalid)
        assertEquals("Unexpected release payload", (result as CatalogResult.Invalid).reason)
    }
}
