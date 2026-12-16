package eu.mokrzycki.viewowl.feature.inspector.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.designsystem.components.EmptyState
import eu.mokrzycki.viewowl.core.designsystem.components.SectionCard
import eu.mokrzycki.viewowl.core.designsystem.components.Tag
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.core.model.LintEngine
import eu.mokrzycki.viewowl.core.model.LintIssue
import eu.mokrzycki.viewowl.core.model.LintSeverity
import eu.mokrzycki.viewowl.feature.inspector.components.InspectorActionButton
import eu.mokrzycki.viewowl.feature.inspector.copyText
import eu.mokrzycki.viewowl.feature.inspector.lintSummary

@Composable
fun LintPage(
    snapshot: InspectionSnapshot,
    onShowNode: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val report = remember(snapshot) { LintEngine.analyze(snapshot) }
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            SectionCard(title = "Static audit") {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Count("Errors", report.errorCount, MaterialTheme.colorScheme.error)
                    Count("Warnings", report.warningCount, MaterialTheme.colorScheme.tertiary)
                    Count("Info", report.infoCount, MaterialTheme.colorScheme.secondary)
                }
                Text(
                    text = "${report.nodeCount} nodes checked offline.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
                InspectorActionButton(
                    label = "Copy lint findings",
                    onClick = { copyText(context, "ViewOwl lint", lintSummary(snapshot)) },
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        if (report.issues.isEmpty()) {
            item {
                EmptyState(
                    title = "No obvious issues",
                    message = "Touch targets, labels, ids and bounds look consistent in this snapshot.",
                    primaryAction = null,
                )
            }
        } else {
            items(report.issues, key = { it.id }) { issue ->
                IssueCard(issue = issue, onShowNode = onShowNode)
            }
        }

        item {
            Text(
                text = "Contrast, font size and clipping are not exposed by Android accessibility metadata, so they are not checked.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Count(label: String, value: Int, color: Color) {
    Column {
        Text(text = value.toString(), style = MaterialTheme.typography.titleLarge, color = color)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun IssueCard(issue: LintIssue, onShowNode: (Int) -> Unit) {
    val color = when (issue.severity) {
        LintSeverity.ERROR -> MaterialTheme.colorScheme.error
        LintSeverity.WARNING -> MaterialTheme.colorScheme.tertiary
        LintSeverity.INFO -> MaterialTheme.colorScheme.secondary
    }
    SectionCard {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tag(issue.severity.name, color)
            issue.nodeUid?.let {
                TextButton(onClick = { onShowNode(it) }) {
                    Text("Show node")
                }
            }
        }
        Text(issue.title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = issue.detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
