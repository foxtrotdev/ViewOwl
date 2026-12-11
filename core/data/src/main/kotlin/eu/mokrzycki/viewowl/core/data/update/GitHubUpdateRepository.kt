package eu.mokrzycki.viewowl.core.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import eu.mokrzycki.viewowl.core.model.AppVersion
import eu.mokrzycki.viewowl.core.model.Checksums
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reads the newest GitHub release and installs its APK.
 *
 * Only https URLs on GitHub hosts are accepted. Every download must match the
 * published SHA-256 checksum and the signer of the installed app, otherwise it
 * is deleted without asking the user.
 */
@Singleton
class GitHubUpdateRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : UpdateRepository {

    override val githubUrl: String = "https://github.com/$REPOSITORY"

    override fun currentVersion(): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull().orEmpty().ifEmpty { "0" }

    override suspend fun check(): UpdateCheck = withContext(Dispatchers.IO) {
        val json = try {
            JSONObject(readText(API_URL))
        } catch (error: UpdateException) {
            return@withContext UpdateCheck.Failed(error.message.orEmpty())
        } catch (error: Exception) {
            return@withContext UpdateCheck.Failed(describe(error))
        }

        val tag = json.optString("tag_name")
        val latest = AppVersion.parse(tag)
            ?: return@withContext UpdateCheck.Failed("Unexpected release tag: \"$tag\"")
        val currentRaw = currentVersion()
        val current = AppVersion.parse(currentRaw)
            ?: return@withContext UpdateCheck.Failed("Unreadable app version: \"$currentRaw\"")

        if (latest <= current) return@withContext UpdateCheck.UpToDate(currentRaw)

        val assets = json.optJSONArray("assets")
        var apk: JSONObject? = null
        var sums: JSONObject? = null
        for (index in 0 until (assets?.length() ?: 0)) {
            val asset = assets?.optJSONObject(index) ?: continue
            val name = asset.optString("name")
            when {
                name.endsWith(".apk", ignoreCase = true) -> apk = asset
                name.endsWith("SHA256SUMS", ignoreCase = true) -> sums = asset
            }
        }
        val apkAsset = apk ?: return@withContext UpdateCheck.Failed("Release has no APK asset")
        val apkUrl = apkAsset.optString("browser_download_url")
        if (!isAllowedUrl(apkUrl)) {
            return@withContext UpdateCheck.Failed("Unexpected download address")
        }
        val sumsUrl = sums?.optString("browser_download_url")?.takeIf(::isAllowedUrl)

        UpdateCheck.Available(
            UpdateRelease(
                tag = tag,
                version = latest,
                apkName = apkAsset.optString("name"),
                apkUrl = apkUrl,
                checksumsUrl = sumsUrl,
                notes = json.optString("body").trim(),
                sizeBytes = apkAsset.optLong("size"),
            ),
        )
    }

    override suspend fun download(
        release: UpdateRelease,
        onProgress: (Float) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, "updates").apply { mkdirs() }
        val partial = File(directory, "${release.apkName}.part")
        val target = File(directory, release.apkName)

        val connection = open(release.apkUrl)
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw UpdateException("Download failed: HTTP $code")
            val total = connection.contentLengthLong.takeIf { it > 0 } ?: release.sizeBytes
            partial.delete()
            connection.inputStream.use { input ->
                partial.outputStream().use { output ->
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
            }
        } catch (error: UpdateException) {
            partial.delete()
            throw error
        } catch (error: Exception) {
            partial.delete()
            throw UpdateException(describe(error))
        } finally {
            connection.disconnect()
        }

        val checksumsUrl = release.checksumsUrl
            ?: throw UpdateException("Release has no SHA256SUMS asset")
        val expected = Checksums.sha256For(readText(checksumsUrl), release.apkName)
            ?: throw UpdateException("SHA256SUMS does not list ${release.apkName}")
        val actual = sha256(partial)
        if (!expected.equals(actual, ignoreCase = true)) {
            partial.delete()
            throw UpdateException("Checksum mismatch — download discarded")
        }
        if (!matchesInstalledSigner(partial)) {
            partial.delete()
            throw UpdateException("Signer does not match the installed app — download discarded")
        }
        if (target.exists()) target.delete()
        if (!partial.renameTo(target)) throw UpdateException("Cannot store the update file")
        onProgress(1f)
        target
    }

    override fun install(file: File): Boolean = runCatching {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.isSuccess

    private fun matchesInstalledSigner(file: File): Boolean {
        val installed = signerDigests(
            context.packageManager.getPackageInfo(context.packageName, signerFlags()),
        )
        val candidate = context.packageManager.getPackageArchiveInfo(file.absolutePath, signerFlags())
            ?: return false
        val downloaded = signerDigests(candidate)
        return installed.isNotEmpty() && installed == downloaded
    }

    @Suppress("DEPRECATION")
    private fun signerFlags(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        PackageManager.GET_SIGNING_CERTIFICATES
    } else {
        @Suppress("DEPRECATION")
        PackageManager.GET_SIGNATURES
    }

    @Suppress("DEPRECATION")
    private fun signerDigests(info: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signing = info.signingInfo ?: return emptySet()
            if (signing.hasMultipleSigners()) {
                signing.apkContentsSigners
            } else {
                signing.signingCertificateHistory
            }
        } else {
            info.signatures ?: return emptySet()
        }
        return signatures.map { sha256(it.toByteArray()) }.toSet()
    }

    private fun readText(url: String): String {
        val connection = open(url)
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw UpdateException(httpMessage(code))
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun httpMessage(code: Int): String = when (code) {
        404 -> "No releases published yet"
        403 -> "GitHub rate limit — try again later"
        else -> "GitHub returned HTTP $code"
    }

    private fun open(url: String): HttpURLConnection {
        if (!isAllowedUrl(url)) throw UpdateException("Unexpected address: $url")
        return (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "ViewOwl-Android")
            setRequestProperty("Accept", "application/vnd.github+json")
        }
    }

    private fun isAllowedUrl(url: String): Boolean = runCatching {
        val parsed = URL(url)
        parsed.protocol == "https" && parsed.host in ALLOWED_HOSTS
    }.getOrDefault(false)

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

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xFF) }

    private fun describe(error: Exception): String = when (error) {
        is java.net.UnknownHostException -> "No internet connection"
        is java.net.SocketTimeoutException -> "GitHub did not answer in time"
        is UpdateException -> error.message.orEmpty()
        else -> error.message?.take(160) ?: "Update check failed"
    }

    private companion object {
        const val REPOSITORY = "foxtrotdev/viewowl"
        const val API_URL = "https://api.github.com/repos/$REPOSITORY/releases/latest"
        val ALLOWED_HOSTS = setOf(
            "api.github.com",
            "github.com",
            "objects.githubusercontent.com",
            "release-assets.githubusercontent.com",
        )
    }
}
