package eu.mokrzycki.viewowl.feature.inspector.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import eu.mokrzycki.viewowl.core.model.ElementGap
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
        else -> this
    }
}

@Composable
internal fun MeasurementBar(selection: MeasurementSelection, density: Float, onReset: () -> Unit) {
    val gap = selection.gap
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .heightIn(min = 48.dp)
            .padding(start = 12.dp, end = 4.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (gap == null) {
            Text(
                if (selection.first == null) "Tap the first element" else "Tap a second element",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            GapValue("Horizontal", dp(gap.horizontalPx, density), Modifier.weight(1f))
            GapValue("Vertical", dp(gap.verticalPx, density), Modifier.weight(1f))
        }
        TextButton(onClick = onReset, enabled = selection.first != null) { Text("Reset") }
    }
}

@Composable
private fun GapValue(label: String, value: String, modifier: Modifier) {
    Column(modifier.padding(vertical = 4.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
