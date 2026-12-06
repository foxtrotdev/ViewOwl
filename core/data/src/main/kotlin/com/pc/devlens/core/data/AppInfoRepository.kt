package com.pc.devlens.core.data

import com.pc.devlens.core.model.AppInfo

interface AppInfoRepository {
    fun load(packageName: String): AppInfo?
}
