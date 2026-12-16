package eu.mokrzycki.viewowl.feature.inspector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.designsystem.components.EmptyState
import eu.mokrzycki.viewowl.core.designsystem.theme.MonoSmallStyle
import eu.mokrzycki.viewowl.feature.inspector.pages.AppPage
import eu.mokrzycki.viewowl.feature.inspector.pages.ElementPage
import eu.mokrzycki.viewowl.feature.inspector.pages.HierarchyPage
import eu.mokrzycki.viewowl.feature.inspector.pages.LayoutPage
import eu.mokrzycki.viewowl.feature.inspector.pages.LintPage
import eu.mokrzycki.viewowl.feature.inspector.pages.StringsPage

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("LongParameterList")
@Composable
fun InspectorScreen(
    state: InspectorUiState,
    onClose: () -> Unit,
    onPickAgain: () -> Unit,
    onSelectNode: (Int?) -> Unit,
    onShowNode: (Int) -> Unit,
    onTabSelected: (InspectorTab) -> Unit,
    onCopyJson: () -> Unit,
    onShareJson: () -> Unit,
    onShareScreenshot: (String) -> Unit,
    onSaveJson: () -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onCopyPackage: (String) -> Unit,
    onOpenPlayStore: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snapshot = state.snapshot
    if (snapshot == null) {
        EmptyState(
            title = "No inspection data",
            message = "The report was lost when the process was recreated. Pick an element again.",
            modifier = modifier,
            primaryAction = "Close" to onClose,
        )
        return
    }

    var exportMenu by remember { mutableStateOf(false) }
    val title = snapshot.appInfo?.label ?: snapshot.targetPackage ?: "Inspection"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    TextButton(onClick = onClose) { Text("Close") }
                },
                title = {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = snapshot.activityClass?.substringAfterLast('.')
                                ?: snapshot.targetPackage.orEmpty(),
                            style = MonoSmallStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    Box {
                        TextButton(onClick = { exportMenu = true }) { Text("Export") }
                        DropdownMenu(expanded = exportMenu, onDismissRequest = { exportMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Copy JSON") },
                                onClick = {
                                    exportMenu = false
                                    onCopyJson()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Share JSON") },
                                onClick = {
                                    exportMenu = false
                                    onShareJson()
                                },
                            )
                            snapshot.screenshotPath?.let { path ->
                                DropdownMenuItem(
                                    text = { Text("Share screenshot (PNG)") },
                                    onClick = {
                                        exportMenu = false
                                        onShareScreenshot(path)
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Save JSON") },
                                onClick = {
                                    exportMenu = false
                                    onSaveJson()
                                },
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${snapshot.nodeCount} nodes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(onClick = onPickAgain) { Text("Pick again") }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            ScrollableTabRow(
                selectedTabIndex = state.tab.ordinal,
                edgePadding = 0.dp,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary,
                divider = {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                },
            ) {
                InspectorTab.entries.forEach { tab ->
                    Tab(
                        selected = state.tab == tab,
                        onClick = { onTabSelected(tab) },
                        text = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 2.dp),
                            )
                        },
                    )
                }
            }

            Box(Modifier.weight(1f)) {
                when (state.tab) {
                    InspectorTab.APP -> AppPage(
                        snapshot = snapshot,
                        onOpenAppInfo = onOpenAppInfo,
                        onUninstall = onUninstall,
                        onCopyPackage = onCopyPackage,
                        onOpenPlayStore = onOpenPlayStore,
                    )
                    InspectorTab.ELEMENT -> ElementPage(
                        snapshot = snapshot,
                        node = state.selectedNode,
                        onSelect = onSelectNode,
                    )
                    InspectorTab.HIERARCHY -> HierarchyPage(
                        snapshot = snapshot,
                        selectedUid = state.selectedUid,
                        onSelect = onSelectNode,
                    )
                    InspectorTab.LAYOUT -> LayoutPage(
                        snapshot = snapshot,
                        node = state.selectedNode,
                        onSelect = onSelectNode,
                    )
                    InspectorTab.STRINGS -> StringsPage(
                        snapshot = snapshot,
                        onSelect = onSelectNode,
                    )
                    InspectorTab.LINT -> LintPage(
                        snapshot = snapshot,
                        onShowNode = onShowNode,
                    )
                }
            }
        }
    }
}
