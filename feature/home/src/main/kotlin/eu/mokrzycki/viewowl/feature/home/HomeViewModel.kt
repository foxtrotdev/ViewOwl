package eu.mokrzycki.viewowl.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eu.mokrzycki.viewowl.core.data.AccessibilityStatusChecker
import eu.mokrzycki.viewowl.core.data.InspectionRepository
import eu.mokrzycki.viewowl.core.data.InspectorController
import eu.mokrzycki.viewowl.core.data.SettingsRepository
import eu.mokrzycki.viewowl.core.data.update.UpdateCheck
import eu.mokrzycki.viewowl.core.data.update.UpdateRepository
import eu.mokrzycki.viewowl.core.data.update.UpdateRelease
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    inspectionRepository: InspectionRepository,
    private val settingsRepository: SettingsRepository,
    private val statusChecker: AccessibilityStatusChecker,
    private val updateRepository: UpdateRepository,
    controller: InspectorController,
) : ViewModel() {

    private val enabled = MutableStateFlow(statusChecker.isEnabled())
    private val updateState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    private var pendingRelease: UpdateRelease? = null
    private var pendingFile: File? = null

    val uiState: StateFlow<HomeUiState> = combine(
        enabled,
        controller.connected,
        settingsRepository.bubbleEnabled,
        inspectionRepository.current,
        updateState,
    ) { accessibilityEnabled, connected, bubbleEnabled, snapshot, update ->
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
            currentVersion = updateRepository.currentVersion(),
            githubUrl = updateRepository.githubUrl,
            update = update,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            accessibilityEnabled = enabled.value,
            bubbleEnabled = settingsRepository.bubbleEnabled.value,
            currentVersion = updateRepository.currentVersion(),
            githubUrl = updateRepository.githubUrl,
        ),
    )

    init {
        checkForUpdates()
    }

    fun refresh() {
        enabled.value = statusChecker.isEnabled()
    }

    fun setBubbleEnabled(value: Boolean) {
        settingsRepository.setBubbleEnabled(value)
    }

    fun checkForUpdates() {
        if (updateState.value is UpdateUiState.Checking ||
            updateState.value is UpdateUiState.Downloading
        ) {
            return
        }
        viewModelScope.launch {
            updateState.value = UpdateUiState.Checking
            when (val result = updateRepository.check()) {
                is UpdateCheck.Available -> {
                    pendingRelease = result.release
                    updateState.value = UpdateUiState.Available(
                        version = result.release.version.toString(),
                        notes = result.release.notes,
                        sizeBytes = result.release.sizeBytes,
                    )
                }

                is UpdateCheck.UpToDate -> updateState.value = UpdateUiState.UpToDate(result.current)
                is UpdateCheck.Failed -> updateState.value = UpdateUiState.Failed(result.message)
            }
        }
    }

    fun downloadUpdate() {
        val release = pendingRelease ?: return
        if (updateState.value is UpdateUiState.Downloading) return
        viewModelScope.launch {
            updateState.value = UpdateUiState.Downloading(0f)
            runCatching {
                updateRepository.download(release) { progress ->
                    updateState.value = UpdateUiState.Downloading(progress)
                }
            }.onSuccess { file ->
                pendingFile = file
                updateState.value = UpdateUiState.Ready(release.version.toString())
            }.onFailure { error ->
                updateState.value = UpdateUiState.Failed(error.message ?: "Download failed")
            }
        }
    }

    fun installUpdate() {
        val file = pendingFile ?: return
        if (!updateRepository.install(file)) {
            updateState.value = UpdateUiState.Failed("Cannot open the system installer")
        }
    }
}
