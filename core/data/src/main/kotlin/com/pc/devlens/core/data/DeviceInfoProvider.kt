package com.pc.devlens.core.data

import com.pc.devlens.core.model.DeviceInfo

interface DeviceInfoProvider {
    fun snapshot(): DeviceInfo
}
