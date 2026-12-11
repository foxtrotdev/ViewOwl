package eu.mokrzycki.viewowl.core.model

data class LayoutGuess(
    val kind: String,
    val confidence: Float,
    val reason: String,
)

/**
 * Heuristic description of the layout container. Accessibility does not expose
 * ViewGroup.LayoutParams, orientation or constraints, so this is explicitly a guess.
 */
object LayoutInference {
    fun infer(node: NodeSnapshot, density: Float): LayoutGuess {
        val children = node.children.filter { it.visible && !it.bounds.isEmpty }
        val classHint = node.shortClass

        if (children.isEmpty()) {
            return LayoutGuess("Leaf view", 1f, "No visible children.")
        }

        if (classHint.contains("LinearLayout", ignoreCase = true)) {
            return LayoutGuess(
                if (looksVertical(children, density)) "LinearLayout (vertical)" else "LinearLayout (horizontal)",
                0.95f,
                "Class name and child order agree.",
            )
        }
        if (classHint.contains("RecyclerView", ignoreCase = true) ||
            classHint.contains("ListView", ignoreCase = true)
        ) {
            return LayoutGuess("List / RecyclerView", 0.9f, "Scrollable list container.")
        }
        if (classHint.contains("ScrollView", ignoreCase = true)) {
            return LayoutGuess("Scroll container", 0.9f, "Scrollable container; children form a column.")
        }
        if (classHint.contains("ConstraintLayout", ignoreCase = true)) {
            return LayoutGuess("ConstraintLayout-like", 0.8f, "Class name suggests constraints.")
        }
        if (classHint.contains("FrameLayout", ignoreCase = true)) {
            return LayoutGuess("FrameLayout-like", 0.8f, "Children may overlap.")
        }
        if (children.size == 1) {
            return LayoutGuess("Wrapper / single child", 0.6f, "One visible child.")
        }

        return when {
            looksVertical(children, density) -> LayoutGuess(
                "Vertical stack",
                0.75f,
                "Children share horizontal edges and are ordered top to bottom.",
            )
            looksHorizontal(children, density) -> LayoutGuess(
                "Horizontal row",
                0.75f,
                "Children share vertical edges and are ordered left to right.",
            )
            hasOverlap(children) -> LayoutGuess(
                "Overlapping / frame-like",
                0.65f,
                "At least two children overlap significantly.",
            )
            else -> LayoutGuess(
                "Constraint / custom layout",
                0.35f,
                "Arrangement does not match a simple stack or row.",
            )
        }
    }

    private fun looksVertical(children: List<NodeSnapshot>, density: Float): Boolean {
        val tolerance = 2f * density
        val sorted = children.sortedBy { it.bounds.top }
        val aligned = sorted.all {
            kotlin.math.abs(it.bounds.left - sorted.first().bounds.left) <= tolerance &&
                kotlin.math.abs(it.bounds.width - sorted.first().bounds.width) <= tolerance
        }
        val sequential = sorted.zipWithNext().all { (a, b) ->
            b.bounds.top >= a.bounds.bottom - tolerance
        }
        return aligned && sequential
    }

    private fun looksHorizontal(children: List<NodeSnapshot>, density: Float): Boolean {
        val tolerance = 2f * density
        val sorted = children.sortedBy { it.bounds.left }
        val aligned = sorted.all {
            kotlin.math.abs(it.bounds.top - sorted.first().bounds.top) <= tolerance &&
                kotlin.math.abs(it.bounds.height - sorted.first().bounds.height) <= tolerance
        }
        val sequential = sorted.zipWithNext().all { (a, b) ->
            b.bounds.left >= a.bounds.right - tolerance
        }
        return aligned && sequential
    }

    private fun hasOverlap(children: List<NodeSnapshot>): Boolean {
        for (i in children.indices) {
            for (j in i + 1 until children.size) {
                val a = children[i].bounds
                val b = children[j].bounds
                val overlap = a.intersectionArea(b)
                val minArea = minOf(a.area, b.area).coerceAtLeast(1)
                if (overlap > minArea * 0.3f) return true
            }
        }
        return false
    }
}
