package eu.mokrzycki.viewowl.feature.inspector.overlay

import eu.mokrzycki.viewowl.core.model.NodeSnapshot

internal data class MeasurementSelection(val first: NodeSnapshot? = null, val second: NodeSnapshot? = null) {
    fun pick(node: NodeSnapshot): MeasurementSelection = when {
        first?.uid == node.uid -> MeasurementSelection(first = second)
        second?.uid == node.uid -> copy(second = null)
        first == null -> copy(first = node)
        second == null -> copy(second = node)
        // A third tap re-measures against the first element instead of doing nothing.
        else -> copy(second = node)
    }
}
