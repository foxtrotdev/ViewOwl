package eu.mokrzycki.viewowl.core.data

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.view.View
import android.view.WindowManager
import eu.mokrzycki.viewowl.core.model.DeviceInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidDeviceInfoProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) : DeviceInfoProvider {
    override fun snapshot(): DeviceInfo {
        val metrics = context.resources.displayMetrics
        var width = metrics.widthPixels
        var height = metrics.heightPixels
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = context.getSystemService(WindowManager::class.java).maximumWindowMetrics.bounds
            width = bounds.width()
            height = bounds.height()
        }
        val configuration = context.resources.configuration
        return DeviceInfo(
            manufacturer = Build.MANUFACTURER.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            model = Build.MODEL.orEmpty(),
            androidRelease = Build.VERSION.RELEASE.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            density = metrics.density,
            widthPx = width,
            heightPx = height,
            locale = Locale.getDefault().toLanguageTag(),
            fontScale = configuration.fontScale,
            darkMode = (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES,
            rtl = configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL,
        )
    }
}
