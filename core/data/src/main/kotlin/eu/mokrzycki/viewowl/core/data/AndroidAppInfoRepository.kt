package eu.mokrzycki.viewowl.core.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import eu.mokrzycki.viewowl.core.model.AppInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidAppInfoRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppInfoRepository {

    @Suppress("DEPRECATION")
    override fun load(packageName: String): AppInfo? {
        return try {
            val pm = context.packageManager
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            } else {
                pm.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
            }
            val app = info.applicationInfo ?: return null
            AppInfo(
                packageName = packageName,
                label = pm.getApplicationLabel(app).toString(),
                versionName = info.versionName,
                versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    info.longVersionCode
                } else {
                    info.versionCode.toLong()
                },
                minSdk = app.minSdkVersion,
                targetSdk = app.targetSdkVersion,
                firstInstallTime = info.firstInstallTime,
                lastUpdateTime = info.lastUpdateTime,
                installer = installerOf(pm, packageName),
                permissions = info.requestedPermissions?.toList().orEmpty(),
            )
        } catch (_: PackageManager.NameNotFoundException) {
            null
        } catch (_: SecurityException) {
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun installerOf(pm: PackageManager, packageName: String): String? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                pm.getInstallSourceInfo(packageName).installingPackageName
            } else {
                pm.getInstallerPackageName(packageName)
            }
        } catch (_: Exception) {
            null
        }
    }
}
