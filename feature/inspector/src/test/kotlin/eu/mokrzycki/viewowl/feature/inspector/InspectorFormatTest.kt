package eu.mokrzycki.viewowl.feature.inspector

import java.util.Locale
import org.junit.Assert.assertEquals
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
}
