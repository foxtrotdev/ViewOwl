package eu.mokrzycki.viewowl.feature.inspector.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.designsystem.components.EmptyState
import eu.mokrzycki.viewowl.core.designsystem.components.MonoSmallText
import eu.mokrzycki.viewowl.core.designsystem.components.PropertyRow
import eu.mokrzycki.viewowl.core.designsystem.components.SectionCard
import eu.mokrzycki.viewowl.core.designsystem.components.Tag
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.core.model.NodeSnapshot
import eu.mokrzycki.viewowl.feature.inspector.components.InspectorActionButton
import eu.mokrzycki.viewowl.feature.inspector.components.NodeHeader
import eu.mokrzycki.viewowl.feature.inspector.copyText
import eu.mokrzycki.viewowl.feature.inspector.dp
import eu.mokrzycki.viewowl.feature.inspector.toReadable

@Composable
fun ElementPage(
    snapshot: InspectionSnapshot,
    node: NodeSnapshot?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    selectionHint: String? = null,
) {
    val context = LocalContext.current
    if (node == null) {
        EmptyState(
            title = "No element selected",
            message = selectionHint ?: "Tap an element on the screen to inspect it.",
            modifier = modifier,
        )
        return
    }

    val parent = snapshot.findNode(node.parentUid)
    val window = snapshot.windows.getOrNull(node.windowIndex)
    val siblings = parent?.children.orEmpty().filter { it.visible }
    val siblingIndex = siblings.indexOfFirst { it.uid == node.uid }
    val previousSibling = siblings.getOrNull(siblingIndex - 1)
    val nextSibling = siblings.getOrNull(siblingIndex + 1)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SectionCard {
                NodeHeader(
                    node = node,
                    onParent = parent?.let { { onSelect(it.uid) } },
                    onPreviousSibling = previousSibling?.let { sibling -> { onSelect(sibling.uid) } },
                    onNextSibling = nextSibling?.let { sibling -> { onSelect(sibling.uid) } },
                    onSelectChild = { onSelect(it) },
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InspectorActionButton("Copy summary") {
                        copyText(context, "ViewOwl element", node.asText(snapshot))
                    }
                    InspectorActionButton("Copy id") {
                        copyText(context, "View id", node.viewId.orEmpty())
                    }
                    InspectorActionButton("Copy text") {
                        copyText(context, "Text", node.textOrDescription.orEmpty())
                    }
                }
            }
        }

        item {
            SectionCard(title = "Identity") {
                PropertyRow("Class", node.className)
                PropertyRow("View id", node.viewId)
                PropertyRow("Package", node.packageName)
                PropertyRow("Unique id", node.uniqueId)
                PropertyRow("Window", window?.let { "#${it.index} ${it.typeName}" })
                PropertyRow("Depth", node.depth.toString())
                PropertyRow("Index in parent", node.indexInParent.toString())
                PropertyRow("Children", node.children.size.toString())
                PropertyRow("Important", node.importantForAccessibility.toString())
            }
        }

        item {
            SectionCard(title = "Text") {
                PropertyRow("Text", node.text)
                PropertyRow("Content desc.", node.contentDescription)
                PropertyRow("Hint", node.hint)
                PropertyRow("Tooltip", node.tooltip)
                PropertyRow("Pane title", node.paneTitle)
                PropertyRow("State desc.", node.stateDescription)
                PropertyRow("Role desc.", node.roleDescription)
                PropertyRow("Error", node.error)
            }
        }

        item {
            SectionCard(title = "Geometry") {
                PropertyRow("Bounds", node.bounds.toReadable())
                PropertyRow("Size", "${node.bounds.width} x ${node.bounds.height} px")
                PropertyRow(
                    "Size dp",
                    "${dp(node.bounds.width, snapshot.device.density)} x ${dp(node.bounds.height, snapshot.device.density)}",
                )
                PropertyRow("Center", "${node.bounds.centerX}, ${node.bounds.centerY}")
                PropertyRow("Parent bounds", parent?.bounds?.toReadable())
                if (parent != null) {
                    PropertyRow("Gap left", dp(node.bounds.left - parent.bounds.left, snapshot.device.density))
                    PropertyRow("Gap top", dp(node.bounds.top - parent.bounds.top, snapshot.device.density))
                    PropertyRow("Gap right", dp(parent.bounds.right - node.bounds.right, snapshot.device.density))
                    PropertyRow("Gap bottom", dp(parent.bounds.bottom - node.bounds.bottom, snapshot.device.density))
                }
            }
        }

        item {
            SectionCard(title = "State") {
                PropertyRow("Visible", node.visible.toString())
                PropertyRow("Enabled", node.enabled.toString())
                PropertyRow("Clickable", node.clickable.toString())
                PropertyRow("Long clickable", node.longClickable.toString())
                PropertyRow("Context clickable", node.contextClickable.toString())
                PropertyRow("Focusable", node.focusable.toString())
                PropertyRow("Focused", node.focused.toString())
                PropertyRow("Scrollable", node.scrollable.toString())
                PropertyRow("Checkable", node.checkable.toString())
                PropertyRow("Checked", node.checked.toString())
                PropertyRow("Selected", node.selected.toString())
                PropertyRow("Password", node.password.toString())
                PropertyRow("Accessibility focus", node.accessibilityFocused.toString())
                PropertyRow("Screen reader focus", node.screenReaderFocusable.toString())
                PropertyRow("Heading", node.heading.toString())
                PropertyRow("Live region", node.liveRegion.toString())
                PropertyRow("Drawing order", node.drawingOrder.toString())
            }
        }

        item {
            SectionCard(title = "Input") {
                PropertyRow("Editable", node.editable.toString())
                PropertyRow("Multi-line", node.multiLine.toString())
                PropertyRow("Input type", "0x${node.inputType.toString(16)}")
                PropertyRow("Selection", "${node.textSelectionStart} … ${node.textSelectionEnd}")
                PropertyRow("Max length", node.maxTextLength.takeIf { it >= 0 }?.toString())
                PropertyRow("Showing hint", node.showingHintText.toString())
                PropertyRow("Text selectable", node.textSelectable.toString())
            }
        }

        item {
            SectionCard(title = "Actions (${node.actions.size})") {
                if (node.actions.isEmpty()) {
                    Text("No actions exposed.", style = MaterialTheme.typography.bodySmall)
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        node.actions.forEach { action ->
                            Tag(action, MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }

        if (node.range != null || node.collection != null || node.collectionItem != null) {
            item {
                SectionCard(title = "Semantics") {
                    node.range?.let {
                        PropertyRow("Range type", it.type.toString())
                        PropertyRow("Range current", it.current.toString())
                        PropertyRow("Range min / max", "${it.min} / ${it.max}")
                    }
                    node.collection?.let {
                        PropertyRow("Rows / columns", "${it.rowCount} / ${it.columnCount}")
                        PropertyRow("Hierarchical", it.hierarchical.toString())
                        PropertyRow("Selection mode", it.selectionMode.toString())
                    }
                    node.collectionItem?.let {
                        PropertyRow("Row / span", "${it.rowIndex} / ${it.rowSpan}")
                        PropertyRow("Column / span", "${it.columnIndex} / ${it.columnSpan}")
                    }
                }
            }
        }

        if (node.extras.isNotEmpty()) {
            item {
                SectionCard(title = "Extras (${node.extras.size})") {
                    node.extras.forEach { (key, value) ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            MonoSmallText(value)
                        }
                    }
                }
            }
        }
    }
}

private fun NodeSnapshot.asText(snapshot: InspectionSnapshot): String = buildString {
    val path = snapshot.pathTo(uid).joinToString(" > ") { it.className.substringAfterLast('.') }
    appendLine("path: $path")
    appendLine("class: $className")
    appendLine("viewId: ${viewId ?: "-"}")
    appendLine("package: $packageName")
    appendLine("bounds: ${bounds.toReadable()}")
    appendLine("size: ${bounds.width}x${bounds.height}px (${dp(bounds.width, snapshot.device.density)} x ${dp(bounds.height, snapshot.device.density)})")
    appendLine("text: ${text ?: "-"}")
    appendLine("contentDescription: ${contentDescription ?: "-"}")
    appendLine("hint: ${hint ?: "-"}")
    appendLine("clickable: $clickable  scrollable: $scrollable  editable: $editable")
    appendLine("actions: ${actions.joinToString()}")
    append("device: ${snapshot.device.manufacturer} ${snapshot.device.model}, API ${snapshot.device.sdkInt}")
}
