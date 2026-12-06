package com.pc.devlens.core.model

/**
 * Finds the most specific visible node at a screen coordinate.
 * Windows are checked from the topmost layer down; inside a window the deepest,
 * smallest node wins (e.g. a Text inside a clickable Row).
 */
object HitTester {
    fun findNodeAt(snapshot: InspectionSnapshot, x: Int, y: Int): NodeSnapshot? {
        val windows = snapshot.windows.sortedByDescending { it.layer }
        for (window in windows) {
            val root = window.root ?: continue
            val hits = ArrayList<NodeSnapshot>()
            root.forEachNode { node ->
                if (node.visible && !node.bounds.isEmpty && node.bounds.contains(x, y)) {
                    hits.add(node)
                }
            }
            if (hits.isNotEmpty()) {
                return hits.maxWithOrNull(
                    compareBy<NodeSnapshot> { it.depth }.thenBy { -it.area },
                )
            }
        }
        return null
    }
}
