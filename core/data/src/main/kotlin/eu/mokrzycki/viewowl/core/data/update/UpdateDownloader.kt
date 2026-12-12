package eu.mokrzycki.viewowl.core.data.update

import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.security.MessageDigest

/**
 * Copies a release asset to a local file and refuses anything whose SHA-256
 * does not match the published checksum. Kept separate from the repository so
 * the transfer can be tested against a local server.
 */
internal class UpdateDownloader(private val http: UpdateHttp = UpdateHttp()) {
    fun download(
        url: String,
        partial: File,
        expectedSha256: String,
        expectedSize: Long,
        onProgress: (Float) -> Unit,
    ) {
        val connection = http.open(url)
        try {
            transfer(connection, partial, expectedSize, onProgress)
        } catch (error: UpdateException) {
            partial.delete()
            throw error
        } catch (error: Exception) {
            partial.delete()
            throw UpdateException(error.message?.take(160) ?: "Download failed", error)
        } finally {
            connection.disconnect()
        }
        verifyChecksum(partial, expectedSha256)
    }

    private fun transfer(
        connection: HttpURLConnection,
        partial: File,
        expectedSize: Long,
        onProgress: (Float) -> Unit,
    ) {
        val code = connection.responseCode
        if (code !in 200..299) throw UpdateException("Download failed: HTTP $code")
        val total = connection.contentLengthLong.takeIf { it > 0 } ?: expectedSize
        partial.delete()
        connection.inputStream.use { input ->
            partial.outputStream().use { output -> copy(input, output, total, onProgress) }
        }
    }

    private fun copy(input: InputStream, output: OutputStream, total: Long, onProgress: (Float) -> Unit) {
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var copied = 0L
        while (true) {
            val read = input.read(buffer)
            if (read <= 0) break
            output.write(buffer, 0, read)
            copied += read
            if (total > 0) onProgress((copied.toFloat() / total).coerceIn(0f, 0.99f))
        }
    }

    private fun verifyChecksum(file: File, expected: String) {
        if (expected.equals(sha256(file), ignoreCase = true)) return
        file.delete()
        throw UpdateException("Checksum mismatch — download discarded")
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xFF) }
    }
}
