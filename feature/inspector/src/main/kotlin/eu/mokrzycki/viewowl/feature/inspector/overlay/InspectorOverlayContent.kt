package eu.mokrzycki.viewowl.feature.inspector.overlay

import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.designsystem.R as DesignSystemR
import eu.mokrzycki.viewowl.core.designsystem.theme.ViewOwlTheme
import eu.mokrzycki.viewowl.core.inspection.InspectionJsonExporter
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.core.model.NodeSnapshot
import eu.mokrzycki.viewowl.feature.inspector.CopyFeedback
import eu.mokrzycki.viewowl.feature.inspector.InspectorTab
import eu.mokrzycki.viewowl.feature.inspector.copyText
import eu.mokrzycki.viewowl.feature.inspector.pages.AppPage
import eu.mokrzycki.viewowl.feature.inspector.pages.ElementPage
import eu.mokrzycki.viewowl.feature.inspector.pages.HierarchyPage
import eu.mokrzycki.viewowl.feature.inspector.pages.LayoutPage
import eu.mokrzycki.viewowl.feature.inspector.pages.LintPage
import eu.mokrzycki.viewowl.feature.inspector.pages.StringsPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun InspectorOverlayContent(
    snapshot: InspectionSnapshot,
    onSelected: (Int) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onCopyJson: (String) -> Unit,
    onShareJson: (String) -> Unit,
    onShareCapture: (Int?) -> Unit,
    onPickAgain: () -> Unit,
    onClose: () -> Unit,
    navigationBarHeightPx: Int = 0,
    onShareScreenshot: () -> Unit = {},
    onOpenPlayStore: (String) -> Unit = {},
) {
    var selectedUid by remember(snapshot) { mutableStateOf<Int?>(null) }
    var tab by remember(snapshot) { mutableStateOf(InspectorTab.ELEMENT) }
    var mode by remember(snapshot) { mutableStateOf(OverlayMode.INSPECT) }
    var measurement by remember(snapshot) { mutableStateOf<MeasurementSelection?>(null) }
    var zoomRequest by remember(snapshot) { mutableStateOf(0) }
    var magnified by remember(snapshot) { mutableStateOf(false) }
    val selected = snapshot.findNode(selectedUid)
    val parent = snapshot.findNode(selected?.parentUid)
    val context = LocalContext.current
    val title = snapshot.appInfo?.label ?: snapshot.targetPackage ?: "Inspection"
    var copyTick by remember { mutableStateOf(0) }
    var copiedVisible by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        CopyFeedback.listener = { copyTick++ }
        onDispose { CopyFeedback.listener = null }
    }
    LaunchedEffect(copyTick) {
        if (copyTick > 0) {
            copiedVisible = true
            delay(1500)
            copiedVisible = false
        }
    }
    val previewImage by produceState<PreviewImage>(
        initialValue = if (snapshot.screenshotPath == null) {
            PreviewImage.Ready(null)
        } else {
            PreviewImage.Loading
        },
        key1 = snapshot.screenshotPath,
    ) {
        val path = snapshot.screenshotPath
        if (path != null) {
            value = PreviewImage.Ready(
                withContext(Dispatchers.IO) { BitmapFactory.decodeFile(path)?.asImageBitmap() },
            )
        }
    }
    val image = when (val state = previewImage) {
        PreviewImage.Loading -> return
        is PreviewImage.Ready -> state.image
    }
    val previewHeightPx = remember(snapshot, navigationBarHeightPx) {
        (snapshot.device.heightPx - navigationBarHeightPx).coerceAtLeast(1)
    }

    fun select(uid: Int, switchToElement: Boolean = false) {
        selectedUid = uid
        onSelected(uid)
        if (switchToElement) tab = InspectorTab.ELEMENT
    }

    fun chooseMode(next: OverlayMode) {
        if (next == OverlayMode.MEASURE) {
            selectedUid = null
            measurement = MeasurementSelection()
        } else {
            measurement = null
        }
        mode = next
    }

    fun toggleZoom() {
        zoomRequest++
    }

    ViewOwlTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(Modifier.fillMaxSize()) {
            BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
                val sideBySide = maxWidth >= 640.dp && maxWidth > maxHeight
                Column(Modifier.fillMaxSize()) {
                    OverlayTopBar(
                        title = title,
                        zoomLabel = if (magnified) "Fit screen" else "Zoom in",
                        showZoom = mode != OverlayMode.APP,
                        onZoom = ::toggleZoom,
                        onClose = onClose,
                        onRefresh = onPickAgain,
                        onCopyJson = { onCopyJson(InspectionJsonExporter.export(snapshot, selectedUid)) },
                        onShareJson = { onShareJson(InspectionJsonExporter.export(snapshot, selectedUid)) },
                        onShareScreenshot = onShareScreenshot,
                        showShareScreenshot = snapshot.screenshotPath != null,
                        onShareCapture = { onShareCapture(selectedUid) },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    when (mode) {
                        OverlayMode.INSPECT -> OverlayInspectContent(
                            snapshot = snapshot,
                            image = image,
                            contentHeightPx = previewHeightPx,
                            selected = selected,
                            parent = parent,
                            zoomRequest = zoomRequest,
                            onPick = { uid -> select(uid) },
                            onCloseElement = { selectedUid = null },
                            onReport = {
                                tab = InspectorTab.ELEMENT
                                mode = OverlayMode.REPORT
                            },
                            onMagnifiedChange = { magnified = it },
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )

                        OverlayMode.MEASURE -> OverlayMeasureContent(
                            snapshot = snapshot,
                            image = image,
                            contentHeightPx = previewHeightPx,
                            measurement = measurement,
                            onMeasurementChange = { measurement = it },
                            zoomRequest = zoomRequest,
                            onMagnifiedChange = { magnified = it },
                            onDone = {
                                measurement = null
                                mode = OverlayMode.INSPECT
                            },
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )

                        OverlayMode.APP -> AppPage(
                            snapshot = snapshot,
                            onOpenAppInfo = onOpenAppInfo,
                            onUninstall = onUninstall,
                            onCopyPackage = { copyText(context, "Package", it) },
                            onOpenPlayStore = onOpenPlayStore,
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )

                        OverlayMode.REPORT -> OverlayReportContent(
                            snapshot = snapshot,
                            image = image,
                            contentHeightPx = previewHeightPx,
                            selected = selected,
                            parent = parent,
                            sideBySide = sideBySide,
                            tab = tab,
                            actions = OverlayActions(
                                onSelect = { uid, switchToElement -> select(uid, switchToElement) },
                                onOpenAppInfo = onOpenAppInfo,
                                onUninstall = onUninstall,
                                onCopyPackage = { copyText(context, "Package", it) },
                                onOpenPlayStore = onOpenPlayStore,
                            ),
                            onTabSelected = { tab = it },
                            zoomRequest = zoomRequest,
                            onMagnifiedChange = { magnified = it },
                            onPick = { uid -> select(uid, switchToElement = true) },
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                    }
                    OverlayModeBar(
                        active = if (mode == OverlayMode.REPORT) OverlayMode.INSPECT else mode,
                        onSelect = ::chooseMode,
                    )
                }
            }
            if (copiedVisible) {
                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shadowElevation = 6.dp,
                ) {
                    Text(
                        text = "Copied to clipboard",
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            }
        }
    }
}

private enum class OverlayMode(val title: String) {
    INSPECT("Inspect"),
    MEASURE("Measure"),
    APP("App"),
    REPORT("Report"),
}

private sealed interface PreviewImage {
    data object Loading : PreviewImage
    data class Ready(val image: ImageBitmap?) : PreviewImage
}

private class OverlayActions(
    val onSelect: (Int, Boolean) -> Unit,
    val onOpenAppInfo: (String) -> Unit,
    val onUninstall: (String) -> Unit,
    val onCopyPackage: (String) -> Unit,
    val onOpenPlayStore: (String) -> Unit,
)

@Composable
private fun OverlayInspectContent(
    snapshot: InspectionSnapshot,
    image: ImageBitmap?,
    contentHeightPx: Int,
    selected: NodeSnapshot?,
    parent: NodeSnapshot?,
    zoomRequest: Int,
    onPick: (Int) -> Unit,
    onCloseElement: () -> Unit,
    onReport: () -> Unit,
    onMagnifiedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        AppPreview(
            snapshot = snapshot,
            image = image,
            contentHeightPx = contentHeightPx,
            selected = selected,
            parent = parent,
            onPick = onPick,
            measurement = null,
            onMeasurementChange = {},
            modifier = Modifier.fillMaxSize(),
            zoomRequest = zoomRequest,
            onMagnifiedChange = onMagnifiedChange,
        )
        if (selected == null) {
            PreviewHint(
                text = if (image != null) "Tap an element to inspect" else "Tap a box to inspect",
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
            )
        } else {
            ElementSheet(
                node = selected,
                onClose = onCloseElement,
                onReport = onReport,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun OverlayMeasureContent(
    snapshot: InspectionSnapshot,
    image: ImageBitmap?,
    contentHeightPx: Int,
    measurement: MeasurementSelection?,
    onMeasurementChange: (MeasurementSelection?) -> Unit,
    zoomRequest: Int,
    onMagnifiedChange: (Boolean) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        MeasureContextBar(selection = measurement, onDone = onDone)
        AppPreview(
            snapshot = snapshot,
            image = image,
            contentHeightPx = contentHeightPx,
            selected = null,
            parent = null,
            onPick = {},
            measurement = measurement,
            onMeasurementChange = onMeasurementChange,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            zoomRequest = zoomRequest,
            onMagnifiedChange = onMagnifiedChange,
        )
    }
}

@Composable
private fun OverlayReportContent(
    snapshot: InspectionSnapshot,
    image: ImageBitmap?,
    contentHeightPx: Int,
    selected: NodeSnapshot?,
    parent: NodeSnapshot?,
    sideBySide: Boolean,
    tab: InspectorTab,
    actions: OverlayActions,
    onTabSelected: (InspectorTab) -> Unit,
    zoomRequest: Int,
    onMagnifiedChange: (Boolean) -> Unit,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reportPreview: @Composable (Modifier) -> Unit = { previewModifier ->
        AppPreview(
            snapshot = snapshot,
            image = image,
            contentHeightPx = contentHeightPx,
            selected = selected,
            parent = parent,
            onPick = onPick,
            measurement = null,
            onMeasurementChange = {},
            modifier = previewModifier,
            zoomRequest = zoomRequest,
            onMagnifiedChange = onMagnifiedChange,
        )
    }
    val reportPanel: @Composable (Modifier) -> Unit = { panelModifier ->
        InspectorPanel(
            snapshot = snapshot,
            selected = selected,
            measuring = false,
            tab = tab,
            onTabSelected = onTabSelected,
            onSelect = actions.onSelect,
            onOpenAppInfo = actions.onOpenAppInfo,
            onUninstall = actions.onUninstall,
            onCopyPackage = actions.onCopyPackage,
            onOpenPlayStore = actions.onOpenPlayStore,
            modifier = panelModifier,
        )
    }
    if (sideBySide) {
        Row(modifier.fillMaxWidth()) {
            reportPreview(Modifier.weight(1f).fillMaxHeight())
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            reportPanel(Modifier.weight(1f).fillMaxHeight())
        }
    } else {
        Column(modifier.fillMaxWidth()) {
            reportPreview(Modifier.weight(0.42f).fillMaxWidth())
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            reportPanel(Modifier.weight(0.58f).fillMaxWidth())
        }
    }
}

@Composable
private fun OverlayTopBar(
    title: String,
    zoomLabel: String,
    showZoom: Boolean,
    onZoom: () -> Unit,
    onClose: () -> Unit,
    onRefresh: () -> Unit,
    onCopyJson: () -> Unit,
    onShareJson: () -> Unit,
    onShareScreenshot: () -> Unit,
    showShareScreenshot: Boolean,
    onShareCapture: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(painterResource(DesignSystemR.drawable.ic_arrow_back), contentDescription = "Back to app")
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
            )
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(painterResource(DesignSystemR.drawable.ic_more_vert), contentDescription = "More options")
                }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(text = { Text("Capture again") }, onClick = {
                    menuOpen = false
                    onRefresh()
                })
                if (showZoom) {
                    DropdownMenuItem(text = { Text(zoomLabel) }, onClick = {
                        menuOpen = false
                        onZoom()
                    })
                }
                DropdownMenuItem(text = { Text("Copy JSON") }, onClick = {
                    menuOpen = false
                    onCopyJson()
                })
                DropdownMenuItem(text = { Text("Share JSON") }, onClick = {
                    menuOpen = false
                    onShareJson()
                })
                if (showShareScreenshot) {
                    DropdownMenuItem(text = { Text("Share screenshot (PNG)") }, onClick = {
                        menuOpen = false
                        onShareScreenshot()
                    })
                }
                DropdownMenuItem(text = { Text("Share capture (ZIP)") }, onClick = {
                    menuOpen = false
                    onShareCapture()
                })
            }
        }
        }
    }
}

@Composable
private fun OverlayModeBar(
    active: OverlayMode,
    onSelect: (OverlayMode) -> Unit,
) {
    val items = listOf(
        Triple(OverlayMode.INSPECT, "Inspect", DesignSystemR.drawable.ic_search),
        Triple(OverlayMode.MEASURE, "Measure", DesignSystemR.drawable.ic_straighten),
        Triple(OverlayMode.APP, "App", DesignSystemR.drawable.ic_apps),
    )
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        items.forEach { (mode, label, icon) ->
            NavigationBarItem(
                selected = mode == active,
                onClick = { onSelect(mode) },
                icon = { Icon(painterResource(icon), contentDescription = null) },
                label = { Text(label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
private fun PreviewHint(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        shape = RoundedCornerShape(50),
        tonalElevation = 2.dp,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun ElementSheet(
    node: NodeSnapshot,
    onClose: () -> Unit,
    onReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val className = node.className?.substringAfterLast('.') ?: "Element"
    val label = node.text?.takeIf { it.isNotBlank() }
        ?: node.contentDescription?.takeIf { it.isNotBlank() }
        ?: node.viewId
        ?: node.className
        ?: "Selected element"
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(className, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(onClick = onReport) { Text("More details") }
            IconButton(onClick = onClose) {
                Icon(painterResource(DesignSystemR.drawable.ic_close), contentDescription = "Close element")
            }
        }
    }
}

@Composable
private fun MeasureContextBar(
    selection: MeasurementSelection?,
    onDone: () -> Unit,
) {
    val hint = when {
        selection?.first == null -> "Tap an element to measure"
        selection.second == null -> "Tap a second element for gap and margins"
        else -> "Tap an element to remeasure"
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = hint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onDone) { Text("Done") }
    }
}

@Composable
private fun InspectorPanel(
    snapshot: InspectionSnapshot,
    selected: NodeSnapshot?,
    measuring: Boolean,
    tab: InspectorTab,
    onTabSelected: (InspectorTab) -> Unit,
    onSelect: (Int, Boolean) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onCopyPackage: (String) -> Unit,
    onOpenPlayStore: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reportTabs = listOf(
        InspectorTab.ELEMENT,
        InspectorTab.HIERARCHY,
        InspectorTab.LAYOUT,
        InspectorTab.STRINGS,
        InspectorTab.LINT,
    )
    Column(modifier.background(MaterialTheme.colorScheme.surface)) {
        ScrollableTabRow(
            selectedTabIndex = reportTabs.indexOf(tab).coerceAtLeast(0),
            edgePadding = 0.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) },
        ) {
            reportTabs.forEach { item ->
                Tab(
                    selected = tab == item,
                    onClick = { onTabSelected(item) },
                    text = { Text(item.title, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                )
            }
        }

        Box(Modifier.weight(1f)) {
            when (tab) {
                InspectorTab.APP -> AppPage(
                    snapshot = snapshot,
                    onOpenAppInfo = onOpenAppInfo,
                    onUninstall = onUninstall,
                    onCopyPackage = onCopyPackage,
                    onOpenPlayStore = onOpenPlayStore,
                )
                InspectorTab.ELEMENT -> ElementPage(
                    snapshot = snapshot,
                    node = selected,
                    onSelect = { uid -> uid?.let { onSelect(it, false) } },
                    selectionHint = "Choose Done in the preview to inspect an element.".takeIf { measuring },
                )
                InspectorTab.HIERARCHY -> HierarchyPage(snapshot, selected?.uid, { onSelect(it, false) })
                InspectorTab.LAYOUT -> LayoutPage(snapshot, selected, { onSelect(it, false) })
                InspectorTab.STRINGS -> StringsPage(snapshot, { onSelect(it, false) })
                InspectorTab.LINT -> LintPage(snapshot, { onSelect(it, true) })
            }
        }
    }
}
