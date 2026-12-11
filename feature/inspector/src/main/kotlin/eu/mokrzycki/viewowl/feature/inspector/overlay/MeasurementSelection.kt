package eu.mokrzycki.viewowl.feature.inspector.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.model.EdgeOffsets
import eu.mokrzycki.viewowl.core.model.ElementGap
import eu.mokrzycki.viewowl.core.model.edgeOffsets
import eu.mokrzycki.viewowl.core.model.NodeSnapshot
import eu.mokrzycki.viewowl.feature.inspector.dp

internal data class MeasurementSelection(val first: NodeSnapshot? = null, val second: NodeSnapshot? = null) {
    val gap: ElementGap?
        get() = first?.let { start -> second?.let { ElementGap.between(start.bounds, it.bounds) } }

    fun pick(node: NodeSnapshot): MeasurementSelection = when {
        first?.uid == node.uid -> MeasurementSelection(first = second)
        second?.uid == node.uid -> copy(second = null)
        first == null -> copy(first = node)
        second == null -> copy(second = node)
        // A third tap re-measures against the first element instead of doing nothing.
        else -> copy(second = node)
    }
}

@Composable
internal fun MeasurementBar(selection: MeasurementSelection, density: Float, onReset: () -> Unit) {
    val gap = selection.gap
    val edges: EdgeOffsets? = selection.first?.let { start ->
        selection.second?.let { end -> edgeOffsets(start.bounds, end.bounds) }
    }
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .heightIn(min = 48.dp)
            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (gap == null) {
                Text(
                    if (selection.first == null) {
                        "Tap the first element"
                    } else {
                        "Tap a second element to see gaps and edge offsets"
                    },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                GapValue("Horizontal", dp(gap.horizontalPx, density), Modifier.weight(1f))
                GapValue("Vertical", dp(gap.verticalPx, density), Modifier.weight(1f))
            }
            TextButton(onClick = onReset, enabled = selection.first != null) { Text("Reset") }
        }
        if (edges != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Edges  L ${signedDp(edges.left, density)}  " +
                    "R ${signedDp(edges.right, density)}  " +
                    "T ${signedDp(edges.top, density)}  " +
                    "B ${signedDp(edges.bottom, density)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Edges compare the second element with the first; 0 means aligned.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}

private fun signedDp(pixels: Int, density: Float): String {
    val value = dp(pixels, density)
    return if (pixels > 0) "+$value" else value
}

@Composable
private fun GapValue(label: String, value: String, modifier: Modifier) {
    Column(modifier.padding(vertical = 4.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
