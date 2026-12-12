package eu.mokrzycki.viewowl.core.data.update

import org.json.JSONObject

/** What a GitHub "latest release" payload offers for the update flow. */
internal data class CatalogRelease(
    val tag: String,
    val apkName: String,
    val apkUrl: String,
    val checksumsUrl: String?,
    val notes: String,
    val sizeBytes: Long,
)

internal sealed interface CatalogResult {
    data class Ok(val release: CatalogRelease) : CatalogResult
    data class Invalid(val reason: String) : CatalogResult
}

/**
 * Reads the latest release payload without touching Android APIs, so the shape
 * of the JSON can be tested with a plain JVM test.
 */
internal object ReleaseCatalog {
    fun parse(json: String): CatalogResult {
        val root = runCatching { JSONObject(json) }.getOrNull()
            ?: return CatalogResult.Invalid("Unexpected release payload")
        val tag = root.optString("tag_name")
        var apk: JSONObject? = null
        var sums: JSONObject? = null
        val assets = root.optJSONArray("assets")
        for (index in 0 until (assets?.length() ?: 0)) {
            val asset = assets?.optJSONObject(index) ?: continue
            val name = asset.optString("name")
            when {
                name.endsWith(".apk", ignoreCase = true) -> apk = asset
                name.endsWith("SHA256SUMS", ignoreCase = true) -> sums = asset
            }
        }
        val apkAsset = apk ?: return CatalogResult.Invalid("Release has no APK asset")
        return CatalogResult.Ok(
            CatalogRelease(
                tag = tag,
                apkName = apkAsset.optString("name"),
                apkUrl = apkAsset.optString("browser_download_url"),
                checksumsUrl = sums?.optString("browser_download_url"),
                notes = root.optString("body").trim(),
                sizeBytes = apkAsset.optLong("size"),
            ),
        )
    }
}
