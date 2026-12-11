package m.mokrzycki.viewowl.core.data

import m.mokrzycki.viewowl.core.model.AppInfo

interface AppInfoRepository {
    fun load(packageName: String): AppInfo?
}
