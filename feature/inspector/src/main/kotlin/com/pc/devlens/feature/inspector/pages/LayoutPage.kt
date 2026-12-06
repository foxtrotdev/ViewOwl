package com.pc.devlens.feature.inspector.pages

import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pc.devlens.core.designsystem.components.EmptyState
import com.pc.devlens.core.designsystem.components.PropertyRow
import com.pc.devlens.core.designsystem.components.SectionCard
import com.pc.devlens.core.model.HitTester
import com.pc.devlens.core.model.InspectionSnapshot
import com.pc.devlens.core.model.IntRect
import com.pc.devlens.core.model.LayoutInference
import com.pc.devlens.core.model.NodeSnapshot
import com.pc.devlens.feature.inspector.dp
import com.pc.devlens.feature.inspector.toReadable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun LayoutPage(
    snapshot: InspectionSnapshot,
    node: NodeSnapshot?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (node == null) {
        EmptyState(
            title = "No element selected",
            message = "Tap the floating lens and pick an element to see its layout geometry.",
            modifier = modifier,
        )
        return
    }

    val parent = snapshot.findNode(node.parentUid)
    val container = parent ?: node
    val guess = remember(container, snapshot) {
        LayoutInference.infer(container, snapshot.device.density)
    }
    val density = snapshot.device.density

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SectionCard(title = "Layout guess") {
                Text(guess.kind, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Confidence ${(guess.confidence * 100).roundToInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = guess.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PropertyRow("Container", container.className)
                PropertyRow("Container bounds", container.bounds.toReadable())
                Text(
                    text = "Android accessibility does not expose layout params or the original XML. This is a heuristic.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            SectionCard(title = "Selected geometry") {
                PropertyRow("Bounds", node.bounds.toReadable())
                PropertyRow("Size px", "${node.bounds.width} x ${node.bounds.height}")
                PropertyRow(
                    "Size dp",
                    "${dp(node.bounds.width, density)} x ${dp(node.bounds.height, density)}",
                )
                PropertyRow("Center", "${node.bounds.centerX}, ${node.bounds.centerY}")
                PropertyRow("Parent", parent?.shortClass)
                if (parent != null) {
                    PropertyRow("Margin left", dp(node.bounds.left - parent.bounds.left, density))
                    PropertyRow("Margin top", dp(node.bounds.top - parent.bounds.top, density))
                    PropertyRow("Margin right", dp(parent.bounds.right - node.bounds.right, density))
                    PropertyRow("Margin bottom", dp(parent.bounds.bottom - node.bounds.bottom, density))
                }
            }
        }

        item {
            SectionCard(title = "Visual map") {
                LayoutCanvas(
                    snapshot = snapshot,
                    selected = node,
                    parent = parent,
                    onSelect = onSelect,
                )
                Text(
                    text = if (snapshot.screenshotPath != null) {
                        "Screenshot captured. Tap any box to select it."
                    } else {
                        "No screenshot (Android 11+ required, or capture failed). Boxes show accessibility bounds."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun LayoutCanvas(
    snapshot: InspectionSnapshot,
    selected: NodeSnapshot,
    parent: NodeSnapshot?,
    onSelect: (Int) -> Unit,
) {
    val density = LocalDensity.current
    val screen = IntRect(0, 0, snapshot.device.widthPx, snapshot.device.heightPx)
    val image by produceState<ImageBitmap?>(initialValue = null, snapshot.screenshotPath) {
        value = withContext(Dispatchers.IO) {
            snapshot.screenshotPath?.let { path ->
                BitmapFactory.decodeFile(path)?.asImageBitmap()
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        val canvasWidth = with(density) { maxWidth.toPx() }
        val canvasHeight = with(density) { maxHeight.toPx() }
        val scale = min(
            canvasWidth / screen.width.coerceAtLeast(1),
            canvasHeight / screen.height.coerceAtLeast(1),
        )
        val offsetX = (canvasWidth - screen.width * scale) / 2f
        val offsetY = (canvasHeight - screen.height * scale) / 2f
        val primary = MaterialTheme.colorScheme.primary
        val secondary = MaterialTheme.colorScheme.secondary
        val tertiary = MaterialTheme.colorScheme.tertiary
        val surface = MaterialTheme.colorScheme.surfaceHigh()
        val paint = remember {
            Paint().apply {
                isAntiAlias = true
                typeface = Typeface.MONOSPACE
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .pointerInput(snapshot, scale, offsetX, offsetY) {
                    detectTapGestures { point ->
                        if (scale <= 0f) return@detectTapGestures
                        val x = ((point.x - offsetX) / scale + screen.left).roundToInt()
                        val y = ((point.y - offsetY) / scale + screen.top).roundToInt()
                        HitTester.findNodeAt(snapshot, x, y)?.let { onSelect(it.uid) }
                    }
                },
        ) {
            drawRect(surface, size = this.size)

            image?.let { bitmap ->
                drawImage(
                    image = bitmap,
                    dstOffset = IntOffset(offsetX.roundToInt(), offsetY.roundToInt()),
                    dstSize = IntSize(
                        (screen.width * scale).roundToInt(),
                        (screen.height * scale).roundToInt(),
                    ),
                    filterQuality = FilterQuality.Low,
                )
            }

            val nodes = snapshot.allNodes
                .asSequence()
                .filter { it.visible && !it.bounds.isEmpty && it.depth <= 6 }
                .take(500)
                .toList()

            nodes.forEach { item ->
                val rect = item.bounds
                val left = offsetX + rect.left * scale
                val top = offsetY + rect.top * scale
                val width = rect.width * scale
                val height = rect.height * scale
                if (width <= 0f || height <= 0f) return@forEach
                val color = when {
                    item.uid == selected.uid -> primary
                    item.uid == parent?.uid -> secondary
                    item.depth % 3 == 0 -> primary.copy(alpha = 0.45f)
                    item.depth % 3 == 1 -> secondary.copy(alpha = 0.4f)
                    else -> tertiary.copy(alpha = 0.35f)
                }
                drawRect(
                    color = color.copy(alpha = 0.08f),
                    topLeft = Offset(left, top),
                    size = Size(width, height),
                )
                drawRect(
                    color = color.copy(alpha = 0.55f),
                    topLeft = Offset(left, top),
                    size = Size(width, height),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }

            val selectedRect = selected.bounds
            val left = offsetX + selectedRect.left * scale
            val top = offsetY + selectedRect.top * scale
            val width = selectedRect.width * scale
            val height = selectedRect.height * scale
            drawRect(
                color = primary.copy(alpha = 0.16f),
                topLeft = Offset(left, top),
                size = Size(width, height),
            )
            drawRect(
                color = primary,
                topLeft = Offset(left, top),
                size = Size(width, height),
                style = Stroke(width = 2.dp.toPx()),
            )

            paint.color = android.graphics.Color.WHITE
            paint.textSize = 10.sp.toPx()
            val label = "${selected.shortClass}${selected.shortId?.let { " #$it" } ?: ""}"
            val labelWidth = paint.measureText(label)
            val labelHeight = paint.textSize + 6.dp.toPx()
            val labelTop = (top - labelHeight).coerceAtLeast(0f)
            drawRect(
                color = Color.Black.copy(alpha = 0.72f),
                topLeft = Offset(left, labelTop),
                size = Size(labelWidth + 8.dp.toPx(), labelHeight),
            )
            drawContext.canvas.nativeCanvas.drawText(
                label,
                left + 4.dp.toPx(),
                labelTop + paint.textSize + 2.dp.toPx(),
                paint,
            )
        }
    }
}

@Composable
private fun androidx.compose.material3.ColorScheme.surfaceHigh(): Color =
    surfaceVariant.copy(alpha = 0.6f)
