package eu.mokrzycki.viewowl.feature.inspector.overlay

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.mokrzycki.viewowl.core.designsystem.theme.measureColor
import eu.mokrzycki.viewowl.core.model.HitTester
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.core.model.MeasurementLine
import eu.mokrzycki.viewowl.core.model.MeasurementSide
import eu.mokrzycki.viewowl.core.model.NodeSnapshot
import eu.mokrzycki.viewowl.core.model.PreviewFrame
import eu.mokrzycki.viewowl.core.model.measurementLines
import eu.mokrzycki.viewowl.feature.inspector.dp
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
    val measure = measureColor
    val textMeasurer = rememberTextMeasurer()
    val measurementDescription = remember(measurement) {
        val first = measurement?.first
        val second = measurement?.second
        if (first == null || second == null) {
            null
        } else {
            measurementLines(first.bounds, second.bounds)
                .takeIf { it.isNotEmpty() }
                ?.joinToString(prefix = "Edge distances in dp: ") {
                    "${it.side.name.lowercase()} ${dp(it.distancePx, snapshot.device.density)}"
                }
        }
    }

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
        Canvas(
            Modifier.weight(1f).fillMaxWidth().clipToBounds()
                .onSizeChanged {
                    if (it != viewport) {
                        viewport = it
                        magnifiedFrame = null
                    }
                }
                .semantics {
                    if (measurementDescription != null) contentDescription = measurementDescription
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
                    drawMeasurement(
                        frame = frame,
                        selection = measurement,
                        primary = primary,
                        measure = measure,
                        textMeasurer = textMeasurer,
                        density = snapshot.device.density,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawMeasurement(
    frame: PreviewFrame,
    selection: MeasurementSelection,
    primary: Color,
    measure: Color,
    textMeasurer: TextMeasurer,
    density: Float,
) {
    listOfNotNull(selection.first, selection.second).forEach {
        drawNode(frame, it, Color.Black, 4.dp.toPx())
        drawNode(frame, it, primary, 2.dp.toPx())
    }
    val first = selection.first ?: return
    val second = selection.second ?: return
    val placed = mutableListOf<Rect>()
    measurementLines(first.bounds, second.bounds).forEach { line ->
        val from = line.canvasPoint(line.fromX, line.fromY, frame)
        val to = line.canvasPoint(line.toX, line.toY, frame)
        if (line.distancePx > 0) {
            drawLine(Color.Black.copy(alpha = 0.45f), from, to, strokeWidth = 3.5.dp.toPx())
            drawLine(measure, from, to, strokeWidth = 2.dp.toPx())
            drawArrowHead(to, from, measure)
            drawArrowHead(from, to, measure)
        }
        drawDistanceLabel(
            textMeasurer = textMeasurer,
            text = dp(line.distancePx, density),
            line = line,
            from = from,
            to = to,
            accent = measure,
            placed = placed,
        )
    }
}

private fun DrawScope.drawArrowHead(tip: Offset, from: Offset, color: Color) {
    val direction = tip - from
    val length = direction.getDistance()
    if (length < 1f) return
    val unit = direction / length
    val normal = Offset(-unit.y, unit.x)
    val size = 5.dp.toPx()
    val base = tip - unit * size
    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(base.x + normal.x * size * 0.6f, base.y + normal.y * size * 0.6f)
        lineTo(base.x - normal.x * size * 0.6f, base.y - normal.y * size * 0.6f)
        close()
    }
    drawPath(path, color)
}

private fun MeasurementLine.canvasPoint(x: Int, y: Int, frame: PreviewFrame): Offset =
    Offset(frame.bounds.left + x * frame.scaleX, frame.bounds.top + y * frame.scaleY)

private val MeasurementLine.horizontal: Boolean
    get() = side == MeasurementSide.LEFT || side == MeasurementSide.RIGHT

private fun DrawScope.drawDistanceLabel(
    textMeasurer: TextMeasurer,
    text: String,
    line: MeasurementLine,
    from: Offset,
    to: Offset,
    accent: Color,
    placed: MutableList<Rect>,
) {
    val measured = textMeasurer.measure(
        AnnotatedString(text),
        style = TextStyle(color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Medium),
    )
    val padding = 3.dp.toPx()
    val gap = 3.dp.toPx()
    val width = measured.size.width + padding * 2
    val height = measured.size.height + padding
    val center = Offset((from.x + to.x) / 2f, (from.y + to.y) / 2f)
    val along = when (line.side) {
        MeasurementSide.TOP -> -(height / 2f + gap)
        MeasurementSide.BOTTOM -> height / 2f + gap
        else -> 0f
    }
    val ideal = if (line.horizontal) {
        Offset(center.x - width / 2f, center.y - height - gap)
    } else {
        Offset(center.x + gap + 1.dp.toPx(), center.y - height / 2f + along)
    }
    var topLeft = clampLabel(ideal, width, height, gap)
    // Close gaps put labels on top of each other; move this one along until it is clear.
    val step = height + gap
    var attempt = 1
    while (attempt <= 4 && placed.any { it.overlaps(Rect(topLeft, Size(width, height))) }) {
        val down = clampLabel(Offset(ideal.x, ideal.y + step * attempt), width, height, gap)
        if (placed.none { it.overlaps(Rect(down, Size(width, height))) }) {
            topLeft = down
            break
        }
        topLeft = clampLabel(Offset(ideal.x, ideal.y - step * attempt), width, height, gap)
        attempt++
    }
    placed += Rect(topLeft, Size(width, height))
    drawRoundRect(accent, topLeft, Size(width, height), CornerRadius(3.dp.toPx()))
    drawText(measured, topLeft = Offset(topLeft.x + padding, topLeft.y + padding / 2))
}

private fun DrawScope.clampLabel(ideal: Offset, width: Float, height: Float, gap: Float): Offset =
    Offset(
        ideal.x.coerceIn(gap, (size.width - width - gap).coerceAtLeast(gap)),
        ideal.y.coerceIn(gap, (size.height - height - gap).coerceAtLeast(gap)),
    )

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
