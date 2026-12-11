package eu.mokrzycki.viewowl.core.model

/**
 * Version parsed from a release tag such as `v1.3.0` or `1.3.0-beta.1`.
 *
 * Comparison follows semantic versioning: numeric parts first, a release
 * without a suffix is newer than the same version with one.
 */
data class AppVersion(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val prerelease: String? = null,
) : Comparable<AppVersion> {

    override fun compareTo(other: AppVersion): Int {
        major.compareTo(other.major).let { if (it != 0) return it }
        minor.compareTo(other.minor).let { if (it != 0) return it }
        patch.compareTo(other.patch).let { if (it != 0) return it }
        return when {
            prerelease == null && other.prerelease == null -> 0
            prerelease == null -> 1
            other.prerelease == null -> -1
            else -> prerelease.compareTo(other.prerelease)
        }
    }

    override fun toString(): String =
        "$major.$minor.$patch" + (prerelease?.let { "-$it" } ?: "")

    companion object {
        private val PATTERN =
            Regex("^v?(\\d+)\\.(\\d+)(?:\\.(\\d+))?(?:-([0-9A-Za-z.-]+))?$")

        fun parse(raw: String): AppVersion? {
            val match = PATTERN.find(raw.trim()) ?: return null
            return AppVersion(
                major = match.groupValues[1].toIntOrNull() ?: return null,
                minor = match.groupValues[2].toIntOrNull() ?: return null,
                patch = match.groupValues.getOrNull(3)?.toIntOrNull() ?: 0,
                prerelease = match.groupValues.getOrNull(4)?.takeIf { it.isNotEmpty() },
            )
        }
    }
}
