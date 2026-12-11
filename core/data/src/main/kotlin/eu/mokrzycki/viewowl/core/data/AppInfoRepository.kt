package eu.mokrzycki.viewowl.core.data

import eu.mokrzycki.viewowl.core.model.AppInfo

interface AppInfoRepository {
    fun load(packageName: String): AppInfo?
}
