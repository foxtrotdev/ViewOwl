package m.mokrzycki.viewowl.feature.inspector

import m.mokrzycki.viewowl.core.model.InspectionSnapshot
import m.mokrzycki.viewowl.core.model.NodeSnapshot

data class InspectorUiState(
    val snapshot: InspectionSnapshot? = null,
    val selectedNode: NodeSnapshot? = null,
    val selectedUid: Int? = null,
    val tab: InspectorTab = InspectorTab.ELEMENT,
)
