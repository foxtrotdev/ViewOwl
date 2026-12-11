package com.pc.viewowl.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pc.viewowl.core.data.AccessibilityStatusChecker
import com.pc.viewowl.core.data.InspectionRepository
import com.pc.viewowl.core.data.InspectorController
import com.pc.viewowl.core.data.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    inspectionRepository: InspectionRepository,
    private val settingsRepository: SettingsRepository,
    private val statusChecker: AccessibilityStatusChecker,
    controller: InspectorController,
) : ViewModel() {

    private val enabled = MutableStateFlow(statusChecker.isEnabled())

    val uiState: StateFlow<HomeUiState> = combine(
        enabled,
        controller.connected,
        settingsRepository.bubbleEnabled,
        inspectionRepository.current,
    ) { accessibilityEnabled, connected, bubbleEnabled, snapshot ->
        HomeUiState(
            accessibilityEnabled = accessibilityEnabled,
            controllerConnected = connected,
            bubbleEnabled = bubbleEnabled,
            lastInspection = snapshot?.let {
                LastInspection(
                    packageName = it.targetPackage,
                    label = it.appInfo?.label ?: it.targetPackage,
                    nodeCount = it.nodeCount,
                    capturedAt = it.capturedAt,
                )
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            accessibilityEnabled = enabled.value,
            bubbleEnabled = settingsRepository.bubbleEnabled.value,
        ),
    )

    fun refresh() {
        enabled.value = statusChecker.isEnabled()
    }

    fun setBubbleEnabled(value: Boolean) {
        settingsRepository.setBubbleEnabled(value)
    }
}
