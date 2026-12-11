package m.mokrzycki.viewowl.core.data

import m.mokrzycki.viewowl.core.model.DeviceInfo

interface DeviceInfoProvider {
    fun snapshot(): DeviceInfo
}
