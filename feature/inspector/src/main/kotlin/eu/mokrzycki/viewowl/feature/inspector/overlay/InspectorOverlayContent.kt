package eu.mokrzycki.viewowl.feature.inspector.overlay

import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.designsystem.theme.ViewOwlTheme
import eu.mokrzycki.viewowl.core.designsystem.R as DesignSystemR
import eu.mokrzycki.viewowl.core.inspection.InspectionJsonExporter
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.core.model.NodeSnapshot
import eu.mokrzycki.viewowl.feature.inspector.InspectorTab
import eu.mokrzycki.viewowl.feature.inspector.copyText
import eu.mokrzycki.viewowl.feature.inspector.pages.AppPage
import eu.mokrzycki.viewowl.feature.inspector.pages.ElementPage
import eu.mokrzycki.viewowl.feature.inspector.pages.HierarchyPage
import eu.mokrzycki.viewowl.feature.inspector.pages.LayoutPage
import eu.mokrzycki.viewowl.feature.inspector.pages.LintPage
import eu.mokrzycki.viewowl.feature.inspector.pages.StringsPage
import kotlinx.coroutines.Dispatchers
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
) {
    var selectedUid by remember(snapshot) { mutableStateOf<Int?>(null) }
    var tab by remember { mutableStateOf(InspectorTab.ELEMENT) }
    var fullPreview by remember { mutableStateOf(true) }
    var measurement by remember(snapshot) { mutableStateOf<MeasurementSelection?>(null) }
    val selected = snapshot.findNode(selectedUid)
    val parent = snapshot.findNode(selected?.parentUid)
    val context = LocalContext.current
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

    fun select(uid: Int, switchToElement: Boolean) {
        selectedUid = uid
        onSelected(uid)
        if (switchToElement) {
            tab = InspectorTab.ELEMENT
            fullPreview = false
        }
    }

    ViewOwlTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
                val sideBySide = maxWidth >= 640.dp && maxWidth > maxHeight
                val preview: @Composable (Modifier) -> Unit = { modifier ->
                    AppPreview(
                        snapshot = snapshot,
                        image = image,
                        contentHeightPx = previewHeightPx,
                        selected = selected,
                        parent = parent,
                        onPick = { select(it, true) },
                        measurement = measurement,
                        onMeasurementChange = { measurement = it },
                        modifier = modifier,
                    )
                }
                val panel: @Composable (Modifier) -> Unit = { modifier ->
                    InspectorPanel(
                        snapshot = snapshot,
                        selected = selected,
                        measuring = measurement != null,
                        tab = tab,
                        onTabSelected = { tab = it },
                        onSelect = ::select,
                        onOpenAppInfo = onOpenAppInfo,
                        onUninstall = onUninstall,
                        onCopyPackage = { copyText(context, "Package", it) },
                        modifier = modifier,
                    )
                }

                Column(Modifier.fillMaxSize()) {
                    InspectorToolbar(
                        onTogglePreview = if (sideBySide) null else ({ fullPreview = !fullPreview }),
                        fullPreview = fullPreview,
                        onClose = onClose,
                        onRefresh = onPickAgain,
                        onCopyJson = { onCopyJson(InspectionJsonExporter.export(snapshot, selectedUid)) },
                        onShareJson = { onShareJson(InspectionJsonExporter.export(snapshot, selectedUid)) },
                        onShareCapture = { onShareCapture(selectedUid) },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    when {
                        sideBySide -> Row(Modifier.fillMaxSize()) {
                            preview(Modifier.weight(1f).fillMaxHeight())
                            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            panel(Modifier.weight(1f).fillMaxHeight())
                        }
                        fullPreview -> preview(Modifier.fillMaxSize())
                        else -> {
                            preview(Modifier.weight(0.47f).fillMaxWidth())
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            panel(Modifier.weight(0.53f).fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

private sealed interface PreviewImage {
    data object Loading : PreviewImage
    data class Ready(val image: ImageBitmap?) : PreviewImage
}

@Composable
private fun InspectorToolbar(
    onTogglePreview: (() -> Unit)?,
    fullPreview: Boolean,
    onClose: () -> Unit,
    onRefresh: () -> Unit,
    onCopyJson: () -> Unit,
    onShareJson: () -> Unit,
    onShareCapture: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onClose) { Text("Back to app") }
        Spacer(Modifier.weight(1f))
        if (onTogglePreview != null) {
            TextButton(onClick = onTogglePreview) {
                Text(if (fullPreview) "Show details" else "Full preview")
            }
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(painterResource(DesignSystemR.drawable.ic_more_vert), contentDescription = "More options")
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(text = { Text("Capture again") }, onClick = {
                    menuOpen = false
                    onRefresh()
                })
                DropdownMenuItem(text = { Text("Copy JSON") }, onClick = {
                    menuOpen = false
                    onCopyJson()
                })
                DropdownMenuItem(text = { Text("Share JSON") }, onClick = {
                    menuOpen = false
                    onShareJson()
                })
                DropdownMenuItem(text = { Text("Share capture (ZIP)") }, onClick = {
                    menuOpen = false
                    onShareCapture()
                })
            }
        }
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
    modifier: Modifier = Modifier,
) {
    Column(modifier.background(MaterialTheme.colorScheme.surface)) {
        Text(
            text = "Inspector",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(start = 16.dp, top = 10.dp),
        )
        ScrollableTabRow(
            selectedTabIndex = tab.ordinal,
            edgePadding = 0.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) },
        ) {
            InspectorTab.entries.forEach { item ->
                Tab(
                    selected = tab == item,
                    onClick = { onTabSelected(item) },
                    text = { Text(item.title, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                )
            }
        }

        Box(Modifier.weight(1f)) {
            when (tab) {
                InspectorTab.APP -> AppPage(snapshot, onOpenAppInfo, onUninstall, onCopyPackage)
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
