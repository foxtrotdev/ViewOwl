package eu.mokrzycki.viewowl.feature.inspector.overlay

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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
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
import eu.mokrzycki.viewowl.core.model.IntRect
import eu.mokrzycki.viewowl.core.model.MeasurementLine
import eu.mokrzycki.viewowl.core.model.MeasurementSide
import eu.mokrzycki.viewowl.core.model.NodeSnapshot
import eu.mokrzycki.viewowl.core.model.PreviewFrame
import eu.mokrzycki.viewowl.core.model.measurementLines
import eu.mokrzycki.viewowl.feature.inspector.dp

@Composable
internal fun AppPreview(
    snapshot: InspectionSnapshot,
    image: ImageBitmap?,
    contentHeightPx: Int,
    selected: NodeSnapshot?,
    parent: NodeSnapshot?,
    onPick: (Int) -> Unit,
    measurement: MeasurementSelection?,
    onMeasurementChange: (MeasurementSelection?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pick by rememberUpdatedState<(NodeSnapshot) -> Unit> { node ->
        if (measurement == null) onPick(node.uid) else onMeasurementChange(measurement.pick(node))
    }
    var viewport by remember { mutableStateOf(IntSize.Zero) }
    var magnifiedFrame by remember(snapshot, contentHeightPx) { mutableStateOf<PreviewFrame?>(null) }
    val fit = remember(snapshot, contentHeightPx, viewport) {
        PreviewFrame.fit(snapshot.device.widthPx, contentHeightPx, viewport.width, viewport.height)
    }
    val containerBounds = remember(snapshot, contentHeightPx) {
        val bounds = snapshot.targetRoot?.bounds?.takeIf { !it.isEmpty }
            ?: snapshot.targetWindow?.bounds?.takeIf { !it.isEmpty }
            ?: IntRect(0, 0, snapshot.device.widthPx, snapshot.device.heightPx)
        if (bounds.bottom <= contentHeightPx) bounds else IntRect(bounds.left, bounds.top, bounds.right, contentHeightPx)
    }
    val frame = magnifiedFrame ?: fit
    val currentFrame by rememberUpdatedState(frame)
    val magnified = magnifiedFrame != null
    val wireframe = remember(snapshot, image) {
        if (image != null) emptyList() else snapshot.allNodes.filter {
            it.visible && !it.bounds.isEmpty && (it.clickable || !it.text.isNullOrBlank())
        }
    }
    val imageSourceHeight = remember(image, snapshot.device.heightPx, contentHeightPx) {
        val bitmap = image
        if (bitmap == null) {
            0
        } else {
            (bitmap.height.toLong() * contentHeightPx / snapshot.device.heightPx.toLong())
                .toInt()
                .coerceIn(1, bitmap.height)
        }
    }
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val outline = MaterialTheme.colorScheme.outline
    val surface = MaterialTheme.colorScheme.surfaceVariant
    val labelSurface = MaterialTheme.colorScheme.surface
    val measure = measureColor
    val textMeasurer = rememberTextMeasurer()
    val measurementDescription = remember(measurement, containerBounds) {
        val first = measurement?.first
        val second = measurement?.second
        when {
            measurement == null -> null
            first == null -> "Measure mode. Tap an element to start measuring."
            second == null -> measurementLines(containerBounds, first.bounds)
                .takeIf { it.isNotEmpty() }
                ?.joinToString(prefix = "Screen margins in dp: ") {
                    "${it.side.name.lowercase()} ${dp(it.distancePx, snapshot.device.density)}"
                }
            else -> {
                val pair = measurementLines(first.bounds, second.bounds)
                val all = measurementLines(first.bounds, second.bounds, containerBounds)
                val margins = all.filterNot { it in pair }
                listOfNotNull(
                    pair.takeIf { it.isNotEmpty() }?.joinToString(prefix = "Edge distances in dp: ") {
                        "${it.side.name.lowercase()} ${dp(it.distancePx, snapshot.device.density)}"
                    },
                    margins.takeIf { it.isNotEmpty() }?.joinToString(prefix = "Screen margins in dp: ") {
                        "${it.side.name.lowercase()} ${dp(it.distancePx, snapshot.device.density)}"
                    },
                ).joinToString(". ").ifEmpty { null }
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
                .testTag("appPreview")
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
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(bitmap.width, imageSourceHeight),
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
                        containerBounds = containerBounds,
                        primary = primary,
                        measure = measure,
                        labelSurface = labelSurface,
                        textMeasurer = textMeasurer,
                        density = snapshot.device.density,
                    )
                }
            }
        }
    }
}

private const val BOLD_MEASURE_STYLE = false

private fun DrawScope.drawMeasurement(
    frame: PreviewFrame,
    selection: MeasurementSelection,
    containerBounds: IntRect,
    primary: Color,
    measure: Color,
    labelSurface: Color,
    textMeasurer: TextMeasurer,
    density: Float,
) {
    val bold = BOLD_MEASURE_STYLE
    listOfNotNull(selection.first, selection.second).forEach {
        if (bold) {
            drawNode(frame, it, Color.Black, 3.dp.toPx())
            drawNode(frame, it, primary, 2.dp.toPx(), alpha = 0.10f)
        } else {
            drawNode(frame, it, primary, 1.5.dp.toPx())
        }
    }
    val first = selection.first ?: return
    val second = selection.second
    val placed = mutableListOf<Rect>()
    val area = Rect(
        frame.bounds.left.toFloat(),
        frame.bounds.top.toFloat(),
        frame.bounds.right.toFloat(),
        frame.bounds.bottom.toFloat(),
    )
    val lines = if (second == null) {
        measurementLines(containerBounds, first.bounds)
    } else {
        measurementLines(first.bounds, second.bounds, containerBounds)
    }
    val shaft = if (bold) 2.dp.toPx() else 1.5.dp.toPx()
    val halo = if (bold) 3.dp.toPx() else 1.2.dp.toPx()
    val headLength = if (bold) 8.dp.toPx() else 7.dp.toPx()
    val headHalfWidth = if (bold) 3.4.dp.toPx() else 2.6.dp.toPx()
    lines.forEach { line ->
        val from = line.canvasPoint(line.fromX, line.fromY, frame)
        val to = line.canvasPoint(line.toX, line.toY, frame)
        drawLine(Color.Black.copy(alpha = if (bold) 0.5f else 0.35f), from, to, strokeWidth = halo)
        drawLine(measure, from, to, strokeWidth = shaft)
        drawArrowHead(to, from, measure, headLength, headHalfWidth)
        drawArrowHead(from, to, measure, headLength, headHalfWidth)
        drawDistanceLabel(
            textMeasurer = textMeasurer,
            text = "${if (line.horizontal) "W" else "H"} ${dp(line.distancePx, density)}",
            line = line,
            from = from,
            to = to,
            accent = measure,
            surface = labelSurface,
            bold = bold,
            placed = placed,
            area = area,
        )
    }
    // Two lines that meet at a corner get a dot so the joint reads as one measurement.
    val points = lines.map { it.canvasPoint(it.fromX, it.fromY, frame) } +
        lines.map { it.canvasPoint(it.toX, it.toY, frame) }
    points.groupBy { it.x to it.y }.values.firstOrNull { it.size > 1 }?.let { shared ->
        drawCircle(measure, radius = 2.5.dp.toPx(), center = shared.first())
        drawCircle(labelSurface, radius = 1.2.dp.toPx(), center = shared.first())
    }
}

private fun DrawScope.drawArrowHead(
    tip: Offset,
    from: Offset,
    color: Color,
    length: Float,
    halfWidth: Float,
) {
    val direction = tip - from
    val distance = direction.getDistance()
    if (distance < 1f) return
    val unit = direction / distance
    val normal = Offset(-unit.y, unit.x)
    val base = tip - unit * length
    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(base.x + normal.x * halfWidth, base.y + normal.y * halfWidth)
        lineTo(base.x - normal.x * halfWidth, base.y - normal.y * halfWidth)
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
    surface: Color,
    bold: Boolean,
    placed: MutableList<Rect>,
    area: Rect,
) {
    val measured = textMeasurer.measure(
        AnnotatedString(text),
        style = TextStyle(
            color = if (bold) Color.Black else accent,
            fontSize = 10.sp,
            fontWeight = if (bold) FontWeight.Medium else FontWeight.Normal,
        ),
    )
    val padding = 2.dp.toPx()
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
        Offset(center.x - width - gap, center.y - height / 2f + along)
    }
    var topLeft = clampLabel(ideal, width, height, gap, area) ?: return
    // Close gaps put labels on top of each other; move this one along until it is clear.
    val step = height + gap
    var attempt = 1
    while (attempt <= 4 && placed.any { it.overlaps(Rect(topLeft, Size(width, height))) }) {
        val down = clampLabel(Offset(ideal.x, ideal.y + step * attempt), width, height, gap, area)
        if (down != null && placed.none { it.overlaps(Rect(down, Size(width, height))) }) {
            topLeft = down
            break
        }
        topLeft = clampLabel(Offset(ideal.x, ideal.y - step * attempt), width, height, gap, area) ?: topLeft
        attempt++
    }
    placed += Rect(topLeft, Size(width, height))
    val radius = CornerRadius(2.dp.toPx())
    if (bold) {
        drawRoundRect(accent, topLeft, Size(width, height), radius)
    } else {
        drawRoundRect(surface, topLeft, Size(width, height), radius)
        drawRoundRect(accent, topLeft, Size(width, height), radius, style = Stroke(1.dp.toPx()))
    }
    drawText(measured, topLeft = Offset(topLeft.x + padding, topLeft.y + padding / 2))
}

private fun clampLabel(ideal: Offset, width: Float, height: Float, gap: Float, area: Rect): Offset? {
    val maxX = area.right - width - gap
    val maxY = area.bottom - height - gap
    val minX = area.left + gap
    val minY = area.top + gap
    if (maxX < minX || maxY < minY) return null
    return Offset(ideal.x.coerceIn(minX, maxX), ideal.y.coerceIn(minY, maxY))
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
