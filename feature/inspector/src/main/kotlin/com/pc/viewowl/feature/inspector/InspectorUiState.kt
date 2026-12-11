package com.pc.viewowl.feature.inspector

import com.pc.viewowl.core.model.InspectionSnapshot
import com.pc.viewowl.core.model.NodeSnapshot

data class InspectorUiState(
    val snapshot: InspectionSnapshot? = null,
    val selectedNode: NodeSnapshot? = null,
    val selectedUid: Int? = null,
    val tab: InspectorTab = InspectorTab.ELEMENT,
)
