package com.pc.devlens.feature.inspector.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pc.devlens.core.designsystem.theme.MonoSmallStyle
import com.pc.devlens.core.model.InspectionSnapshot
import com.pc.devlens.core.model.NodeSnapshot
import com.pc.devlens.core.model.forEachNode

private data class TreeRow(val node: NodeSnapshot, val depth: Int)

@Composable
fun HierarchyPage(
    snapshot: InspectionSnapshot,
    selectedUid: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf<Set<Int>>(emptySet()) }
    val listState = rememberLazyListState()

    LaunchedEffect(selectedUid, snapshot) {
        if (selectedUid != null) {
            expanded = expanded + snapshot.pathTo(selectedUid).map { it.uid }
        }
    }

    val rows = remember(snapshot, query, expanded) {
        buildRows(snapshot, query.trim(), expanded)
    }

    LaunchedEffect(selectedUid, rows) {
        val index = rows.indexOfFirst { it.node.uid == selectedUid }
        if (index >= 0) {
            listState.animateScrollToItem(index)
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
                val hasChildren = node.children.isNotEmpty()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.background,
                        )
                        .clickable { onSelect(node.uid) }
                        .padding(
                            start = (10 + row.depth.coerceAtMost(18) * 12).dp,
                            end = 12.dp,
                            top = 7.dp,
                            bottom = 7.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when {
                            !hasChildren -> " "
                            expanded.contains(node.uid) || query.isNotBlank() -> "▾"
                            else -> "▸"
                        },
                        style = MonoSmallStyle,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .width(18.dp)
                            .clickable(enabled = hasChildren) {
                                expanded = if (expanded.contains(node.uid)) {
                                    expanded - node.uid
                                } else {
                                    expanded + node.uid
                                }
                            },
                    )
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = node.shortClass,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            node.shortId?.let {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = it,
                                    style = MonoSmallStyle,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                )
                            }
                        }
                        val label = node.textOrDescription
                        if (!label.isNullOrBlank()) {
                            Text(
                                text = label,
                                style = MonoSmallStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (!node.visible) {
                        Text(
                            text = "hidden",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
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

private fun NodeSnapshot.walk(action: (NodeSnapshot) -> Unit) = forEachNode(action)
