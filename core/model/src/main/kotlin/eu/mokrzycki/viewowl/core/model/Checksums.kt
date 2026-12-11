package eu.mokrzycki.viewowl.core.model

/** Helper for the `SHA256SUMS` file published next to every release. */
object Checksums {

    /**
     * Returns the checksum for [fileName], or `null` when the file does not
     * list it. Accepts both `hash  name` and `hash *name` formats.
     */
    fun sha256For(sumsFile: String, fileName: String): String? =
        sumsFile.lineSequence().firstNotNullOfOrNull { line ->
            val parts = line.trim().split(Regex("\\s+"))
            if (parts.size < 2) return@firstNotNullOfOrNull null
            val name = parts.last().removePrefix("*")
            if (name != fileName) return@firstNotNullOfOrNull null
            parts.first().lowercase().takeIf { it.length == 64 && it.all { char -> char.isHexDigit() } }
        }

    private fun Char.isHexDigit(): Boolean =
        this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'
}
