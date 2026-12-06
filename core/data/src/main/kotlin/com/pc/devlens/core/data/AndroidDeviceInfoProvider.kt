package com.pc.devlens.core.data

import android.content.Context
import android.os.Build
import android.view.WindowManager
import com.pc.devlens.core.model.DeviceInfo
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
        return DeviceInfo(
            manufacturer = Build.MANUFACTURER.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            model = Build.MODEL.orEmpty(),
            androidRelease = Build.VERSION.RELEASE.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            density = metrics.density.coerceAtLeast(1f),
            widthPx = width,
            heightPx = height,
            locale = Locale.getDefault().toLanguageTag(),
        )
    }
}
