package eu.mokrzycki.viewowl.feature.inspector

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eu.mokrzycki.viewowl.core.data.InspectionRepository
import eu.mokrzycki.viewowl.core.inspection.InspectionJsonExporter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class InspectorViewModel @Inject constructor(
    private val repository: InspectionRepository,
) : ViewModel() {

    private val tab = MutableStateFlow(InspectorTab.ELEMENT)

    val uiState: StateFlow<InspectorUiState> = combine(
        repository.current,
        repository.selectedUid,
        tab,
    ) { snapshot, uid, selectedTab ->
        val node = snapshot?.findNode(uid) ?: snapshot?.targetRoot
        InspectorUiState(
            snapshot = snapshot,
            selectedNode = node,
            selectedUid = node?.uid,
            tab = selectedTab,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InspectorUiState(),
    )

    fun select(uid: Int?) {
        repository.select(uid)
    }

    fun showNode(uid: Int) {
        repository.select(uid)
        tab.value = InspectorTab.ELEMENT
    }

    fun setTab(value: InspectorTab) {
        tab.value = value
    }

    fun exportJson(): String? {
        val snapshot = uiState.value.snapshot ?: return null
        return InspectionJsonExporter.export(snapshot, uiState.value.selectedUid)
    }
}
