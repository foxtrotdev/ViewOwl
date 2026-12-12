package eu.mokrzycki.viewowl.core.data.update

import java.net.HttpURLConnection
import java.net.URL

/**
 * Small HTTP helper for the update check. Only https URLs on known GitHub hosts
 * are allowed, so a tampered release cannot point the app at another server.
 */
internal class UpdateHttp(
    private val allowedHosts: Set<String> = ALLOWED_HOSTS,
    private val allowedProtocols: Set<String> = setOf("https"),
) {
    fun isAllowed(url: String): Boolean = runCatching {
        val parsed = URL(url)
        parsed.protocol in allowedProtocols && parsed.host in allowedHosts
    }.getOrDefault(false)

    fun readText(url: String): String {
        val connection = open(url)
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw UpdateException(httpMessage(code))
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    fun open(url: String): HttpURLConnection {
        if (!isAllowed(url)) throw UpdateException("Unexpected address: $url")
        return (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "ViewOwl-Android")
            setRequestProperty("Accept", "application/vnd.github+json")
        }
    }

    private fun httpMessage(code: Int): String = when (code) {
        404 -> "No releases published yet"
        403 -> "GitHub rate limit — try again later"
        else -> "GitHub returned HTTP $code"
    }

    companion object {
        val ALLOWED_HOSTS = setOf(
            "api.github.com",
            "github.com",
            "objects.githubusercontent.com",
            "release-assets.githubusercontent.com",
        )
    }
}
