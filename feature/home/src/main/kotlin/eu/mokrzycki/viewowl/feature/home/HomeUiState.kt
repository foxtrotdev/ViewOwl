package eu.mokrzycki.viewowl.feature.home

data class LastInspection(
    val packageName: String?,
    val label: String?,
    val nodeCount: Int,
    val capturedAt: Long,
)

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data class UpToDate(val version: String) : UpdateUiState
    data class Available(
        val version: String,
        val notes: String,
        val sizeBytes: Long,
    ) : UpdateUiState

    data class Downloading(val progress: Float) : UpdateUiState
    data class Ready(val version: String) : UpdateUiState
    data class Failed(val message: String) : UpdateUiState
}

data class HomeUiState(
    val accessibilityEnabled: Boolean = false,
    val controllerConnected: Boolean = false,
    val bubbleEnabled: Boolean = false,
    val lastInspection: LastInspection? = null,
    val currentVersion: String = "",
    val githubUrl: String = "",
    val update: UpdateUiState = UpdateUiState.Idle,
) {
    val canInspect: Boolean get() = accessibilityEnabled && controllerConnected
}
