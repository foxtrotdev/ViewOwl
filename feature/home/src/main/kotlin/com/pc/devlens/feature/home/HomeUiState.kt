package com.pc.devlens.feature.home

data class LastInspection(
    val packageName: String?,
    val label: String?,
    val nodeCount: Int,
    val capturedAt: Long,
)

data class HomeUiState(
    val accessibilityEnabled: Boolean = false,
    val controllerConnected: Boolean = false,
    val bubbleEnabled: Boolean = true,
    val lastInspection: LastInspection? = null,
) {
    val canInspect: Boolean get() = accessibilityEnabled && controllerConnected
}
