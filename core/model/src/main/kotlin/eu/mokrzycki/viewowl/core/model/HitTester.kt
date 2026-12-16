package eu.mokrzycki.viewowl.core.model

/**
 * Finds the most specific visible node at a screen coordinate.
 * Exact hits use the deepest, smallest node in the topmost window. A tap on
 * list row padding resolves to the clickable row block instead of a distant label.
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
            val hit = hits.maxWithOrNull(compareBy<NodeSnapshot> { it.depth }.thenBy { -it.area }) ?: continue
            return resolveListPadding(snapshot, hit, x, y)
        }
        return null
    }

    private fun resolveListPadding(snapshot: InspectionSnapshot, hit: NodeSnapshot, x: Int, y: Int): NodeSnapshot {
        if (hit.hasText || hit.checkable || hit.editable || hit.isImageLike || hit.range != null) return hit
        if (hit.clickable && hit.children.isEmpty()) return hit

        val ancestors = snapshot.pathTo(hit.uid)
        val listIndex = ancestors.indexOfLast { node -> node.isListContainer() && node.bounds.contains(x, y) }
        if (listIndex < 0) return hit

        val row = ancestors.getOrNull(listIndex + 1) ?: return hit
        // A widget inside the row can be hit through its unlabeled decoration.
        val control = ancestors.drop(listIndex + 2).lastOrNull { node ->
            node.visible && node.isInteractiveControl() && node.bounds.contains(x, y)
        }
        if (control != null && control.uid != hit.uid) return control
        // A compact element inside the row is a real target: a badge, an icon
        // panel or a small decoration. Wide row-level padding means the row itself.
        if (hit.bounds.width * 2 <= row.bounds.width) return hit
        return row.takeIf { it.clickable || it.hasText } ?: hit
    }

    private fun NodeSnapshot.isListContainer(): Boolean =
        collection != null || shortClass == "RecyclerView" ||
            shortClass == "ListView" || shortClass == "GridView"

    private fun NodeSnapshot.isInteractiveControl(): Boolean =
        clickable || checkable || editable || range != null
}
