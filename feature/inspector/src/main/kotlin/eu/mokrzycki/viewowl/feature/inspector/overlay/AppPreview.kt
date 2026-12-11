package eu.mokrzycki.viewowl.feature.inspector.overlay

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import eu.mokrzycki.viewowl.core.model.HitTester
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.core.model.NodeSnapshot
import eu.mokrzycki.viewowl.core.model.PreviewFrame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun AppPreview(
    snapshot: InspectionSnapshot,
    selected: NodeSnapshot?,
    parent: NodeSnapshot?,
    onPick: (Int) -> Unit,
    measurement: MeasurementSelection?,
    onMeasurementChange: (MeasurementSelection?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val image by produceState<ImageBitmap?>(initialValue = null, snapshot.screenshotPath) {
        value = withContext(Dispatchers.IO) {
            snapshot.screenshotPath?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() }
        }
    }
    val pick by rememberUpdatedState<(NodeSnapshot) -> Unit> { node ->
        if (measurement == null) onPick(node.uid) else onMeasurementChange(measurement.pick(node))
    }
    var viewport by remember { mutableStateOf(IntSize.Zero) }
    var magnifiedFrame by remember(snapshot) { mutableStateOf<PreviewFrame?>(null) }
    val fit = remember(snapshot, viewport) {
        PreviewFrame.fit(snapshot.device.widthPx, snapshot.device.heightPx, viewport.width, viewport.height)
    }
    val frame = magnifiedFrame ?: fit
    val currentFrame by rememberUpdatedState(frame)
    val magnified = magnifiedFrame != null
    val wireframe = remember(snapshot, image) {
        if (image != null) emptyList() else snapshot.allNodes.filter {
            it.visible && !it.bounds.isEmpty && (it.clickable || !it.text.isNullOrBlank())
        }
    }
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val outline = MaterialTheme.colorScheme.outline
    val surface = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("App preview", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = when {
                        measurement != null && magnified -> "Drag to move"
                        measurement != null -> "Tap again to deselect"
                        magnified -> "Drag to move · Tap to inspect"
                        image != null -> "Tap an element to inspect"
                        else -> "Tap a box to inspect"
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            TextButton(
                onClick = { onMeasurementChange(if (measurement == null) MeasurementSelection() else null) },
            ) {
                Text(if (measurement == null) "Measure" else "Done")
            }
            TextButton(
                enabled = !fit.bounds.isEmpty,
                onClick = {
                    val anchor = measurement?.second ?: measurement?.first ?: selected
                    magnifiedFrame = if (magnified) null else fit.magnify(
                        paneWidth = viewport.width,
                        paneHeight = viewport.height,
                        factor = 2.5f,
                        anchor = anchor?.bounds?.let { PreviewFrame.ScreenPoint(it.centerX, it.centerY) },
                    )
                },
            ) {
                Text(if (magnified) "Fit screen" else "Zoom in")
            }
        }
        if (measurement != null) {
            MeasurementBar(measurement, snapshot.device.density) { onMeasurementChange(MeasurementSelection()) }
            Spacer(Modifier.height(8.dp))
        }
        Canvas(
            Modifier.weight(1f).fillMaxWidth().clipToBounds()
                .onSizeChanged {
                    if (it != viewport) {
                        viewport = it
                        magnifiedFrame = null
                    }
                }
                .pointerInput(snapshot) {
                    detectTapGestures { point ->
                        val screenPoint = currentFrame.screenPoint(point.x, point.y) ?: return@detectTapGestures
                        HitTester.findNodeAt(snapshot, screenPoint.x, screenPoint.y)?.let(pick)
                    }
                }
                .pointerInput(magnified) {
                    if (magnified) {
                        detectDragGestures { change, distance ->
                            change.consume()
                            magnifiedFrame = magnifiedFrame?.pan(size.width, size.height, distance.x, distance.y)
                        }
                    }
                },
        ) {
            val bounds = frame.bounds
            if (bounds.isEmpty) return@Canvas
            clipRect(bounds.left.toFloat(), bounds.top.toFloat(), bounds.right.toFloat(), bounds.bottom.toFloat()) {
                val bitmap = image
                if (bitmap == null) {
                    drawRect(surface)
                    wireframe.forEach { drawNode(frame, it, outline, 1.dp.toPx()) }
                } else {
                    drawImage(
                        image = bitmap,
                        dstOffset = IntOffset(bounds.left, bounds.top),
                        dstSize = IntSize(bounds.width, bounds.height),
                        filterQuality = FilterQuality.Medium,
                    )
                }
                if (measurement == null) {
                    parent?.let {
                        drawNode(frame, it, Color.Black, 2.dp.toPx())
                        drawNode(frame, it, secondary, 1.dp.toPx())
                    }
                    selected?.let {
                        drawNode(frame, it, Color.Black, 4.dp.toPx())
                        drawNode(frame, it, primary, 2.dp.toPx(), alpha = 0.18f)
                    }
                } else {
                    drawMeasurement(frame, measurement, primary)
                }
            }
        }
    }
}

private fun DrawScope.drawMeasurement(
    frame: PreviewFrame,
    selection: MeasurementSelection,
    primary: Color,
) {
    listOfNotNull(selection.first, selection.second).forEach {
        drawNode(frame, it, Color.Black, 4.dp.toPx())
        drawNode(frame, it, primary, 2.dp.toPx())
    }
    val gap = selection.gap ?: return
    if (gap.horizontalPx == 0 && gap.verticalPx == 0) return
    val from = Offset(frame.bounds.left + gap.fromX * frame.scaleX, frame.bounds.top + gap.fromY * frame.scaleY)
    val to = Offset(frame.bounds.left + gap.toX * frame.scaleX, frame.bounds.top + gap.toY * frame.scaleY)
    drawLine(Color.Black, from, to, strokeWidth = 4.dp.toPx())
    drawLine(primary, from, to, strokeWidth = 2.dp.toPx())
}

private fun DrawScope.drawNode(
    frame: PreviewFrame,
    node: NodeSnapshot,
    color: Color,
    stroke: Float,
    alpha: Float = 0f,
) {
    val rect = node.bounds
    if (rect.isEmpty) return
    val position = Offset(frame.bounds.left + rect.left * frame.scaleX, frame.bounds.top + rect.top * frame.scaleY)
    val size = Size(rect.width * frame.scaleX, rect.height * frame.scaleY)
    if (alpha > 0) drawRect(color.copy(alpha = alpha), position, size)
    drawRect(color, position, size, style = Stroke(stroke))
}
