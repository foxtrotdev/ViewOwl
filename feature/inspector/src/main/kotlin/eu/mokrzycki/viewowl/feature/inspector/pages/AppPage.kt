package eu.mokrzycki.viewowl.feature.inspector.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.designsystem.components.MonoSmallText
import eu.mokrzycki.viewowl.core.designsystem.components.PropertyRow
import eu.mokrzycki.viewowl.core.designsystem.components.SectionCard
import eu.mokrzycki.viewowl.core.designsystem.components.SectionTitle
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.feature.inspector.appVersionSummary
import eu.mokrzycki.viewowl.feature.inspector.bugReportSummary
import eu.mokrzycki.viewowl.feature.inspector.components.InspectorActionButton
import eu.mokrzycki.viewowl.feature.inspector.copyText
import eu.mokrzycki.viewowl.feature.inspector.environmentSummary
import eu.mokrzycki.viewowl.feature.inspector.formatTimestamp
import eu.mokrzycki.viewowl.feature.inspector.toReadable

@Composable
fun AppPage(
    snapshot: InspectionSnapshot,
    onOpenAppInfo: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onCopyPackage: (String) -> Unit,
    onOpenPlayStore: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val app = snapshot.appInfo
    val packageName = snapshot.targetPackage
    val context = LocalContext.current
    var showAllPermissions by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SectionCard(title = "Application") {
                Text(
                    text = app?.label ?: packageName ?: "Unknown app",
                    style = MaterialTheme.typography.titleLarge,
                )
                if (app == null && packageName != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Package metadata is not visible to ViewOwl (package visibility).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                Spacer(Modifier.height(10.dp))
                PropertyRow("Package", app?.packageName ?: packageName)
                PropertyRow("Version", app?.versionName ?: "—")
                PropertyRow("Version code", app?.versionCode?.toString())
                PropertyRow("minSdk", app?.minSdk?.toString())
                PropertyRow("targetSdk", app?.targetSdk?.toString())
                PropertyRow("Installed", app?.firstInstallTime?.let(::formatTimestamp))
                PropertyRow("Updated", app?.lastUpdateTime?.let(::formatTimestamp))
                PropertyRow("Installer", app?.installer)
            }
        }

        item {
            SectionCard(title = "Current window") {
                PropertyRow("Activity", snapshot.activityClass)
                PropertyRow("Captured", formatTimestamp(snapshot.capturedAt))
                PropertyRow("Nodes", snapshot.nodeCount.toString())
                PropertyRow("Windows", snapshot.windows.size.toString())
                PropertyRow("Device", "${snapshot.device.manufacturer} ${snapshot.device.model}")
                PropertyRow("Android", "${snapshot.device.androidRelease} (API ${snapshot.device.sdkInt})")
                PropertyRow("Screen", "${snapshot.device.widthPx} x ${snapshot.device.heightPx} px")
            }
        }

        item {
            SectionCard(title = "Windows") {
                snapshot.windows.forEach { window ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "#${window.index} ${window.typeName}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            if (window.focused) {
                                Text(
                                    text = "focused",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        MonoSmallText("layer ${window.layer} • ${window.nodeCount} nodes • ${window.bounds.toReadable()}")
                    }
                }
            }
        }

        app?.permissions?.takeIf { it.isNotEmpty() }?.let { permissions ->
            item {
                SectionCard(title = "Requested permissions (${permissions.size})") {
                    val visible = if (showAllPermissions) permissions else permissions.take(8)
                    SelectionContainer {
                        Column {
                            visible.forEach { MonoSmallText(it) }
                        }
                    }
                    if (permissions.size > 8) {
                        TextButton(onClick = { showAllPermissions = !showAllPermissions }) {
                            Text(if (showAllPermissions) "Show less" else "Show all")
                        }
                    }
                }
            }
        }

        if (packageName != null) {
            item {
                SectionCard(title = "Actions") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        InspectorActionButton("Open app info") { onOpenAppInfo(packageName) }
                        InspectorActionButton("Uninstall app") { onUninstall(packageName) }
                        InspectorActionButton("Open in Play Store") { onOpenPlayStore(packageName) }
                    }
                }
            }
        }

        item {
            SectionCard(title = "Bug report") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InspectorActionButton("Copy issue summary") {
                        copyText(context, "ViewOwl issue summary", bugReportSummary(snapshot))
                    }
                    InspectorActionButton("Copy device & display info") {
                        copyText(context, "ViewOwl environment", environmentSummary(snapshot))
                    }
                }
            }
        }

        item {
            SectionCard(title = "Details") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (packageName != null) {
                        InspectorActionButton("Copy package name") { onCopyPackage(packageName) }
                    }
                    if (app != null) {
                        InspectorActionButton("Copy app version") {
                            copyText(context, "App version", appVersionSummary(snapshot))
                        }
                    }
                    snapshot.activityClass?.let { activity ->
                        InspectorActionButton("Copy screen name") {
                            copyText(context, "Activity", activity)
                        }
                    }
                }
            }
        }

        item {
            SectionTitle("Privacy")
            Spacer(Modifier.height(6.dp))
            Text(
                text = "This report was built on the device. ViewOwl has no network permission.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
