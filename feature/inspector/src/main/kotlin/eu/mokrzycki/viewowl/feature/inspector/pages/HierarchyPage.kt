package eu.mokrzycki.viewowl.feature.inspector.pages

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.designsystem.theme.MonoSmallStyle
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.core.model.NodeSnapshot

private data class TreeRow(val node: NodeSnapshot, val depth: Int)

@Composable
fun HierarchyPage(
    snapshot: InspectionSnapshot,
    selectedUid: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var expanded by remember(snapshot) { mutableStateOf<Set<Int>>(emptySet()) }
    var pendingReveal by remember(snapshot) { mutableStateOf<Int?>(null) }
    val listState = rememberLazyListState()
    val filter = query.trim()
    val rows = remember(snapshot, filter, expanded) {
        buildRows(snapshot, filter, expanded)
    }

    LaunchedEffect(selectedUid, snapshot, filter) {
        if (selectedUid == null) return@LaunchedEffect
        val parents = snapshot.pathTo(selectedUid).dropLast(1).map { it.uid }
        expanded = expanded + parents
        pendingReveal = selectedUid
    }

    LaunchedEffect(rows, pendingReveal) {
        val uid = pendingReveal ?: return@LaunchedEffect
        val index = rows.indexOfFirst { it.node.uid == uid }
        if (index >= 0) {
            if (listState.layoutInfo.visibleItemsInfo.none { it.key == uid }) listState.scrollToItem(index)
            pendingReveal = null
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Filter class, id or text") },
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${rows.size} rows",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (query.isNotBlank()) {
                    TextButton(onClick = { query = "" }) { Text("Clear") }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(rows, key = { it.node.uid }) { row ->
                val node = row.node
                val selected = node.uid == selectedUid
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.background,
                        )
                        .padding(start = (4 + row.depth.coerceAtMost(10) * 5).dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (node.children.isNotEmpty() && filter.isEmpty()) {
                        val isExpanded = node.uid in expanded
                        BranchButton(node.label, isExpanded) {
                            expanded = if (isExpanded) expanded - node.uid else expanded + node.uid
                        }
                    } else {
                        Spacer(Modifier.width(48.dp))
                    }
                    HierarchyNodeLabel(node, Modifier.weight(1f), onClick = { onSelect(node.uid) })
                }
            }
        }
    }
}

@Composable
private fun BranchButton(label: String, expanded: Boolean, onClick: () -> Unit) {
    val color = MaterialTheme.colorScheme.primary
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp).semantics {
            contentDescription = if (expanded) "Collapse $label" else "Expand $label"
        },
    ) {
        Canvas(Modifier.size(24.dp)) {
            val chevron = Path().apply {
                moveTo(size.width * 0.38f, size.height * 0.23f)
                lineTo(size.width * 0.65f, size.height * 0.50f)
                lineTo(size.width * 0.38f, size.height * 0.77f)
            }
            rotate(if (expanded) 90f else 0f) {
                drawPath(chevron, color, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}

@Composable
private fun HierarchyNodeLabel(node: NodeSnapshot, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier.heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClickLabel = "Select element", onClick = onClick)
            .padding(end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(node.shortClass, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                node.shortId?.let {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = it,
                        style = MonoSmallStyle,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            node.textOrDescription?.let {
                Text(
                    text = it,
                    style = MonoSmallStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (!node.visible) {
            Text("hidden", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

private fun buildRows(
    snapshot: InspectionSnapshot,
    query: String,
    expanded: Set<Int>,
): List<TreeRow> {
    val roots = snapshot.windows.sortedByDescending { it.layer }.mapNotNull { it.root }
    val rows = ArrayList<TreeRow>()

    if (query.isBlank()) {
        roots.forEach { root -> addVisible(root, 0, expanded, rows) }
        return rows
    }

    val included = HashSet<Int>()
    snapshot.allNodes.forEach { node ->
        if (node.matches(query)) {
            included.add(node.uid)
            snapshot.pathTo(node.uid).forEach { included.add(it.uid) }
        }
    }
    roots.forEach { root -> addFiltered(root, 0, included, rows) }
    return rows
}

private fun addVisible(
    node: NodeSnapshot,
    depth: Int,
    expanded: Set<Int>,
    out: MutableList<TreeRow>,
) {
    out.add(TreeRow(node, depth))
    if (expanded.contains(node.uid)) {
        node.children.forEach { addVisible(it, depth + 1, expanded, out) }
    }
}

private fun addFiltered(
    node: NodeSnapshot,
    depth: Int,
    included: Set<Int>,
    out: MutableList<TreeRow>,
) {
    if (!included.contains(node.uid)) return
    out.add(TreeRow(node, depth))
    node.children.forEach { addFiltered(it, depth + 1, included, out) }
}

private fun NodeSnapshot.matches(query: String): Boolean {
    val q = query.lowercase()
    return shortClass.lowercase().contains(q) ||
        viewId?.lowercase()?.contains(q) == true ||
        text?.lowercase()?.contains(q) == true ||
        contentDescription?.lowercase()?.contains(q) == true ||
        hint?.lowercase()?.contains(q) == true
}
