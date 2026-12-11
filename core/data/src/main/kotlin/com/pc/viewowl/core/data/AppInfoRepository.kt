package com.pc.viewowl.core.data

import com.pc.viewowl.core.model.AppInfo

interface AppInfoRepository {
    fun load(packageName: String): AppInfo?
}
