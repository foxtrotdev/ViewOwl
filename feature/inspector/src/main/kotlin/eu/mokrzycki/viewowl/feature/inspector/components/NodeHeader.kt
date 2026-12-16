package eu.mokrzycki.viewowl.feature.inspector.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.designsystem.components.Tag
import eu.mokrzycki.viewowl.core.designsystem.theme.MonoSmallStyle
import eu.mokrzycki.viewowl.core.model.NodeSnapshot

@Composable
fun NodeHeader(
    node: NodeSnapshot,
    modifier: Modifier = Modifier,
    onParent: (() -> Unit)? = null,
    onPreviousSibling: (() -> Unit)? = null,
    onNextSibling: (() -> Unit)? = null,
    onSelectChild: ((Int) -> Unit)? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = node.shortClass,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            node.shortId?.let {
                Spacer(Modifier.width(8.dp))
                Tag(text = it)
            }
        }
        Text(
            text = node.className,
            style = MonoSmallStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        node.textOrDescription?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (node.clickable) Tag("clickable", MaterialTheme.colorScheme.primary)
            if (node.scrollable) Tag("scrollable", MaterialTheme.colorScheme.secondary)
            if (node.editable) Tag("editable", MaterialTheme.colorScheme.tertiary)
            if (node.selected) Tag("selected", MaterialTheme.colorScheme.tertiary)
            if (!node.visible) Tag("invisible", MaterialTheme.colorScheme.error)
        }
        if (onParent != null || onSelectChild != null || onPreviousSibling != null || onNextSibling != null) {
            Spacer(Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (onParent != null) {
                    InspectorActionButton("Parent") { onParent() }
                }
                if (onPreviousSibling != null) {
                    InspectorActionButton("Prev") { onPreviousSibling() }
                }
                if (onNextSibling != null) {
                    InspectorActionButton("Next") { onNextSibling() }
                }
                if (onSelectChild != null) {
                    val firstChild = node.children.firstOrNull { it.visible }
                    if (firstChild != null) {
                        InspectorActionButton("First child") { onSelectChild(firstChild.uid) }
                    }
                }
            }
        }
    }
}
