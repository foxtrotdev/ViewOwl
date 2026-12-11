package eu.mokrzycki.viewowl.feature.inspector.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.designsystem.components.MonoSmallText
import eu.mokrzycki.viewowl.core.designsystem.components.PropertyRow
import eu.mokrzycki.viewowl.core.designsystem.components.SectionCard
import eu.mokrzycki.viewowl.core.designsystem.components.SectionTitle
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.feature.inspector.formatTimestamp
import eu.mokrzycki.viewowl.feature.inspector.toReadable

@Composable
fun AppPage(
    snapshot: InspectionSnapshot,
    onOpenAppInfo: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onCopyPackage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val app = snapshot.appInfo
    val packageName = snapshot.targetPackage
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

        item {
            SectionCard(title = "Actions") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (packageName != null) {
                        Button(onClick = { onOpenAppInfo(packageName) }) {
                            Text("App info")
                        }
                        OutlinedButton(onClick = { onUninstall(packageName) }) {
                            Text("Uninstall")
                        }
                    }
                }
                if (packageName != null) {
                    Spacer(Modifier.height(4.dp))
                    TextButton(onClick = { onCopyPackage(packageName) }) {
                        Text("Copy package name")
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
