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
import java.io.File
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

    private val http = UpdateHttp()
    private val downloader = UpdateDownloader(http)

    override val githubUrl: String = "https://github.com/$REPOSITORY"

    override fun currentVersion(): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull().orEmpty().ifEmpty { "0" }

    override suspend fun check(): UpdateCheck = withContext(Dispatchers.IO) {
        val json = try {
            http.readText(API_URL)
        } catch (error: UpdateException) {
            return@withContext UpdateCheck.Failed(error.message.orEmpty())
        } catch (error: Exception) {
            return@withContext UpdateCheck.Failed(describe(error))
        }

        val catalog = when (val parsed = ReleaseCatalog.parse(json)) {
            is CatalogResult.Invalid -> return@withContext UpdateCheck.Failed(parsed.reason)
            is CatalogResult.Ok -> parsed.release
        }
        val latest = AppVersion.parse(catalog.tag)
            ?: return@withContext UpdateCheck.Failed("Unexpected release tag: \"${catalog.tag}\"")
        val currentRaw = currentVersion()
        val current = AppVersion.parse(currentRaw)
            ?: return@withContext UpdateCheck.Failed("Unreadable app version: \"$currentRaw\"")

        if (latest <= current) return@withContext UpdateCheck.UpToDate(currentRaw)

        if (!http.isAllowed(catalog.apkUrl)) {
            return@withContext UpdateCheck.Failed("Unexpected download address")
        }

        UpdateCheck.Available(
            UpdateRelease(
                tag = catalog.tag,
                version = latest,
                apkName = catalog.apkName,
                apkUrl = catalog.apkUrl,
                checksumsUrl = catalog.checksumsUrl?.takeIf(http::isAllowed),
                notes = catalog.notes,
                sizeBytes = catalog.sizeBytes,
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

        val checksumsUrl = release.checksumsUrl
            ?: throw UpdateException("Release has no SHA256SUMS asset")
        val expected = Checksums.sha256For(http.readText(checksumsUrl), release.apkName)
            ?: throw UpdateException("SHA256SUMS does not list ${release.apkName}")
        downloader.download(release.apkUrl, partial, expected, release.sizeBytes, onProgress)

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
            context.packageManager.getPackageInfo(context.packageName, SignerFlags.forSdk(Build.VERSION.SDK_INT)),
        )
        val candidate = context.packageManager.getPackageArchiveInfo(file.absolutePath, SignerFlags.forSdk(Build.VERSION.SDK_INT))
            ?: return false
        val downloaded = signerDigests(candidate)
        return installed.isNotEmpty() && installed == downloaded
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
    }
}
