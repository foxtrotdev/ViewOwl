package com.pc.devlens.feature.inspector

import com.pc.devlens.core.model.InspectionSnapshot
import com.pc.devlens.core.model.NodeSnapshot

data class InspectorUiState(
    val snapshot: InspectionSnapshot? = null,
    val selectedNode: NodeSnapshot? = null,
    val selectedUid: Int? = null,
    val tab: InspectorTab = InspectorTab.ELEMENT,
)
