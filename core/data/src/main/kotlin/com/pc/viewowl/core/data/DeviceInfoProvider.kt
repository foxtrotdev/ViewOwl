package com.pc.viewowl.core.data

import com.pc.viewowl.core.model.DeviceInfo

interface DeviceInfoProvider {
    fun snapshot(): DeviceInfo
}
