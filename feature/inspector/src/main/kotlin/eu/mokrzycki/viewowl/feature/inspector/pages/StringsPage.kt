package eu.mokrzycki.viewowl.feature.inspector.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.designsystem.components.EmptyState
import eu.mokrzycki.viewowl.core.designsystem.components.MonoSmallText
import eu.mokrzycki.viewowl.core.designsystem.components.SectionCard
import eu.mokrzycki.viewowl.core.designsystem.components.Tag
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.core.model.NodeSnapshot
import eu.mokrzycki.viewowl.feature.inspector.copyText

private data class StringEntry(
    val node: NodeSnapshot,
    val value: String,
    val duplicateCount: Int,
)

@Composable
fun StringsPage(
    snapshot: InspectionSnapshot,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }

    val allEntries = remember(snapshot) {
        val entries = snapshot.allNodes.mapNotNull { node ->
            val value = node.textOrDescription
                ?: node.hint?.takeIf { it.isNotBlank() }
                ?: node.tooltip?.takeIf { it.isNotBlank() }
            value?.takeIf { it.isNotBlank() }?.let { node to it }
        }
        val counts = entries.groupingBy { it.second }.eachCount()
        entries.map { (node, value) -> StringEntry(node, value, counts[value] ?: 1) }
    }

    val visible = remember(allEntries, query) {
        val q = query.trim()
        if (q.isBlank()) allEntries else allEntries.filter {
            it.value.contains(q, ignoreCase = true) ||
                it.node.viewId?.contains(q, ignoreCase = true) == true ||
                it.node.shortClass.contains(q, ignoreCase = true)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Filter text, id or class") },
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${visible.size} strings • ${visible.map { it.value }.distinct().size} unique",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (query.isNotBlank()) {
                    TextButton(onClick = { query = "" }) { Text("Clear") }
                }
            }
        }

        if (visible.isEmpty()) {
            EmptyState(
                title = "No text found",
                message = "This screen exposes no text, content description or hint through accessibility.",
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(visible, key = { it.node.uid }) { entry ->
                SectionCard {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(entry.node.uid) },
                    ) {
                        Text(
                            text = entry.value,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                        MonoSmallText(
                            "${entry.node.viewId ?: entry.node.shortClass} • ${entry.value.length} chars" +
                                if (entry.duplicateCount > 1) " • x${entry.duplicateCount}" else "",
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (entry.duplicateCount > 1) {
                            Tag("duplicate", MaterialTheme.colorScheme.tertiary)
                        }
                        TextButton(onClick = { copyText(context, "String", entry.value) }) {
                            Text("Copy")
                        }
                        TextButton(onClick = { onSelect(entry.node.uid) }) {
                            Text("Show node")
                        }
                    }
                }
            }
        }
    }
}
