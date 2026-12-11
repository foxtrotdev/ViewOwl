package eu.mokrzycki.viewowl.core.data

import eu.mokrzycki.viewowl.core.model.DeviceInfo

interface DeviceInfoProvider {
    fun snapshot(): DeviceInfo
}
