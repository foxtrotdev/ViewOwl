package eu.mokrzycki.viewowl.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChecksumsTest {

    private val sums = """
        aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa  viewowl-1.2.0.apk
        BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB *viewowl-1.3.0.apk
    """.trimIndent()

    @Test
    fun findsChecksumForGivenFile() {
        assertEquals(
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
            Checksums.sha256For(sums, "viewowl-1.2.0.apk"),
        )
    }

    @Test
    fun handlesStarMarkerAndLowercases() {
        assertEquals(
            "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
            Checksums.sha256For(sums, "viewowl-1.3.0.apk"),
        )
    }

    @Test
    fun returnsNullWhenFileIsMissing() {
        assertNull(Checksums.sha256For(sums, "viewowl-9.9.9.apk"))
    }

    @Test
    fun rejectsMalformedChecksum() {
        assertNull(Checksums.sha256For("nothash  viewowl-1.2.0.apk", "viewowl-1.2.0.apk"))
    }
}
