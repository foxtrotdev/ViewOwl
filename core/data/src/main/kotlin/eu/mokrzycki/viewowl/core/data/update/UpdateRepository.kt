package eu.mokrzycki.viewowl.core.data.update

import eu.mokrzycki.viewowl.core.model.AppVersion
import java.io.File

/** A published GitHub release that can be installed over the current build. */
data class UpdateRelease(
    val tag: String,
    val version: AppVersion,
    val apkName: String,
    val apkUrl: String,
    val checksumsUrl: String?,
    val notes: String,
    val sizeBytes: Long,
)

sealed interface UpdateCheck {
    data class Available(val release: UpdateRelease) : UpdateCheck
    data class UpToDate(val current: String) : UpdateCheck
    data class Failed(val message: String) : UpdateCheck
}

/** Raised when a downloaded build cannot be trusted or opened. */
class UpdateException(message: String, cause: Throwable? = null) : Exception(message, cause)

interface UpdateRepository {
    val githubUrl: String
    fun currentVersion(): String
    suspend fun check(): UpdateCheck
    suspend fun download(release: UpdateRelease, onProgress: (Float) -> Unit): File
    fun install(file: File): Boolean
}
