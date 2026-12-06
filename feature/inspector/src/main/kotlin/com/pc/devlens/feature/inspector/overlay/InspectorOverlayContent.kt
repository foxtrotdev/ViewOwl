package com.pc.devlens.feature.inspector.overlay

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pc.devlens.core.designsystem.theme.DevLensTheme
import com.pc.devlens.core.designsystem.theme.MonoSmallStyle
import com.pc.devlens.core.inspection.InspectionJsonExporter
import com.pc.devlens.core.model.HitTester
import com.pc.devlens.core.model.InspectionSnapshot
import com.pc.devlens.core.model.NodeSnapshot
import com.pc.devlens.feature.inspector.InspectorTab
import com.pc.devlens.feature.inspector.copyText
import com.pc.devlens.feature.inspector.pages.AppPage
import com.pc.devlens.feature.inspector.pages.ElementPage
import com.pc.devlens.feature.inspector.pages.HierarchyPage
import com.pc.devlens.feature.inspector.pages.LayoutPage
import com.pc.devlens.feature.inspector.pages.LintPage
import com.pc.devlens.feature.inspector.pages.StringsPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Frozen, single-window inspector: the captured app screen stays visible while
 * the panel is expanded. No separate Activity is launched.
 */
@Composable
fun InspectorOverlayContent(
    snapshot: InspectionSnapshot,
    onSelected: (Int) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onCopyJson: (String) -> Unit,
    onShareJson: (String) -> Unit,
    onPickAgain: () -> Unit,
    onClose: () -> Unit,
) {
    var selectedUid by remember { mutableStateOf<Int?>(null) }
    var tab by remember { mutableStateOf(InspectorTab.ELEMENT) }
    var panelExpanded by remember { mutableStateOf(true) }

    val selected = snapshot.findNode(selectedUid)
    val parent = snapshot.findNode(selected?.parentUid)
    val context = LocalContext.current
    val image by produceState<ImageBitmap?>(initialValue = null, snapshot.screenshotPath) {
        value = withContext(Dispatchers.IO) {
            snapshot.screenshotPath?.let { path ->
                BitmapFactory.decodeFile(path)?.asImageBitmap()
            }
        }
    }

    fun select(uid: Int, switchToElement: Boolean) {
        selectedUid = uid
        panelExpanded = true
        onSelected(uid)
        if (switchToElement) tab = InspectorTab.ELEMENT
    }

    DevLensTheme {
        Box(Modifier.fillMaxSize()) {
            OverlayBackdrop(
                snapshot = snapshot,
                image = image,
                selected = selected,
                parent = parent,
                onPick = { uid -> select(uid, switchToElement = true) },
            )
            OverlayTopBar(
                selected = selected,
                panelExpanded = panelExpanded,
                onTogglePanel = { panelExpanded = !panelExpanded },
                onPickAgain = onPickAgain,
                onClose = onClose,
                onCopyJson = {
                    onCopyJson(InspectionJsonExporter.export(snapshot, selectedUid))
                },
                onShareJson = {
                    onShareJson(InspectionJsonExporter.export(snapshot, selectedUid))
                },
                modifier = Modifier.align(Alignment.TopCenter),
            )
            OverlayPanel(
                snapshot = snapshot,
                selectedUid = selectedUid,
                selected = selected,
                tab = tab,
                expanded = panelExpanded,
                onToggleExpanded = { panelExpanded = !panelExpanded },
                onTabSelected = { tab = it },
                onSelect = { uid, switchToElement -> select(uid, switchToElement) },
                onOpenAppInfo = onOpenAppInfo,
                onUninstall = onUninstall,
                onCopyPackage = { packageName ->
                    copyText(context, "Package", packageName)
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun OverlayBackdrop(
    snapshot: InspectionSnapshot,
    image: ImageBitmap?,
    selected: NodeSnapshot?,
    parent: NodeSnapshot?,
    onPick: (Int) -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(snapshot) {
                detectTapGestures { offset ->
                    val x = (offset.x / size.width * snapshot.device.widthPx).roundToInt()
                    val y = (offset.y / size.height * snapshot.device.heightPx).roundToInt()
                    HitTester.findNodeAt(snapshot, x, y)?.let { onPick(it.uid) }
                }
            },
    ) {
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.18f)))
        } else {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.12f)))
        }

        Canvas(Modifier.fillMaxSize()) {
            val scaleX = size.width / snapshot.device.widthPx.coerceAtLeast(1)
            val scaleY = size.height / snapshot.device.heightPx.coerceAtLeast(1)

            fun drawNode(node: NodeSnapshot, color: Color, filled: Boolean) {
                val bounds = node.bounds
                val topLeft = Offset(bounds.left * scaleX, bounds.top * scaleY)
                val drawSize = Size(bounds.width * scaleX, bounds.height * scaleY)
                if (drawSize.width <= 0f || drawSize.height <= 0f) return
                if (filled) {
                    drawRect(color.copy(alpha = 0.14f), topLeft, drawSize)
                }
                drawRect(
                    color = color,
                    topLeft = topLeft,
                    size = drawSize,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }

            parent?.let { drawNode(it, secondary.copy(alpha = 0.7f), filled = false) }
            selected?.let { drawNode(it, primary, filled = true) }
        }
    }
}

@Composable
private fun OverlayTopBar(
    selected: NodeSnapshot?,
    panelExpanded: Boolean,
    onTogglePanel: () -> Unit,
    onPickAgain: () -> Unit,
    onClose: () -> Unit,
    onCopyJson: () -> Unit,
    onShareJson: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var exportMenu by remember { mutableStateOf(false) }
    val title = selected?.let {
        buildString {
            append(it.shortClass)
            it.shortId?.let { id -> append("  #").append(id) }
        }
    } ?: "Tap an element to inspect"

    Surface(
        modifier = modifier
            .padding(top = 28.dp, start = 12.dp, end = 12.dp, bottom = 8.dp)
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
        color = Color(0xF21B1B1F),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MonoSmallStyle,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onTogglePanel,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp),
            ) {
                Text(if (panelExpanded) "▾" else "▴")
            }
            TextButton(
                onClick = onPickAgain,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
            ) {
                Text("Pick")
            }
            Box {
                TextButton(
                    onClick = { exportMenu = true },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                ) {
                    Text("Export")
                }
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
                }
            }
            TextButton(
                onClick = onClose,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
            ) {
                Text("✕")
            }
        }
    }
}

@Composable
private fun OverlayPanel(
    snapshot: InspectionSnapshot,
    selectedUid: Int?,
    selected: NodeSnapshot?,
    tab: InspectorTab,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onTabSelected: (InspectorTab) -> Unit,
    onSelect: (Int, Boolean) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onCopyPackage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(if (expanded) 0.60f else 0.13f),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 16.dp),
            ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .background(MaterialTheme.colorScheme.outline, RoundedCornerShape(2.dp)),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "INSPECTOR",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.weight(1f))
                if (!expanded) {
                    Text(
                        text = selected?.shortClass ?: "Tap an element",
                        style = MonoSmallStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                TextButton(
                    onClick = onToggleExpanded,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp),
                ) {
                    Text(if (expanded) "▾" else "▴")
                }
            }

            if (!expanded) return@Column

            ScrollableTabRow(
                selectedTabIndex = tab.ordinal,
                edgePadding = 0.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                divider = {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                },
            ) {
                InspectorTab.entries.forEach { item ->
                    Tab(
                        selected = tab == item,
                        onClick = { onTabSelected(item) },
                        text = {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 2.dp),
                            )
                        },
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
                    )
                    InspectorTab.ELEMENT -> ElementPage(
                        snapshot = snapshot,
                        node = selected,
                        onSelect = { uid -> uid?.let { onSelect(it, false) } },
                    )
                    InspectorTab.HIERARCHY -> HierarchyPage(
                        snapshot = snapshot,
                        selectedUid = selectedUid,
                        onSelect = { onSelect(it, false) },
                    )
                    InspectorTab.LAYOUT -> LayoutPage(
                        snapshot = snapshot,
                        node = selected,
                        onSelect = { onSelect(it, false) },
                    )
                    InspectorTab.STRINGS -> StringsPage(
                        snapshot = snapshot,
                        onSelect = { onSelect(it, false) },
                    )
                    InspectorTab.LINT -> LintPage(
                        snapshot = snapshot,
                        onShowNode = { onSelect(it, true) },
                    )
                }
            }
        }
        }
    }
}
