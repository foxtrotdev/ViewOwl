package eu.mokrzycki.viewowl.core.inspection

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import eu.mokrzycki.viewowl.core.model.AppInfo
import eu.mokrzycki.viewowl.core.model.CollectionItemSnapshot
import eu.mokrzycki.viewowl.core.model.CollectionSnapshot
import eu.mokrzycki.viewowl.core.model.DeviceInfo
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.core.model.IntRect
import eu.mokrzycki.viewowl.core.model.NodeSnapshot
import eu.mokrzycki.viewowl.core.model.RangeSnapshot
import eu.mokrzycki.viewowl.core.model.WindowSnapshot
import eu.mokrzycki.viewowl.core.model.WindowType
import java.util.concurrent.atomic.AtomicInteger

/**
 * Copies the live AccessibilityNodeInfo tree into immutable, Android-free snapshots.
 * The copy is deliberate: the live tree changes while the user is inspecting it.
 */
object SnapshotCapture {
    private const val MAX_DEPTH = 80
    private const val MAX_NODES = 8000

    fun capture(
        service: AccessibilityService,
        foregroundPackage: String?,
        activityClass: String?,
        appInfo: AppInfo?,
        device: DeviceInfo,
    ): InspectionSnapshot {
        val counter = AtomicInteger(0)
        val captured = ArrayList<WindowSnapshot>()
        val metrics = service.resources.displayMetrics
        val displayArea = (metrics.widthPixels * metrics.heightPixels).coerceAtLeast(1)
        val liveWindows = service.windows.orEmpty()
            .filter { it.root != null }
            .sortedByDescending { it.layer }

        for (window in liveWindows) {
            val root = window.root ?: continue
            val packageName = root.packageName?.toString()
            val bounds = Rect()
            window.getBoundsInScreen(bounds)
            val tooSmall = bounds.width() * bounds.height() < displayArea * 0.03f
            val skip = packageName == null ||
                packageName == service.packageName ||
                packageName == "com.android.systemui" ||
                window.type == WindowType.ACCESSIBILITY_OVERLAY ||
                window.type == WindowType.SPLIT_SCREEN_DIVIDER ||
                window.type == WindowType.MAGNIFICATION_OVERLAY ||
                tooSmall
            if (skip) {
                recycle(root)
                continue
            }

            val index = captured.size
            val node = captureNode(
                node = root,
                windowIndex = index,
                depth = 0,
                parentUid = null,
                indexInParent = -1,
                counter = counter,
            )
            recycle(root)
            captured.add(
                WindowSnapshot(
                    index = index,
                    id = window.id,
                    type = window.type,
                    typeName = WindowType.name(window.type),
                    layer = window.layer,
                    active = window.isActive,
                    focused = window.isFocused,
                    accessibilityFocused = window.isAccessibilityFocused,
                    bounds = bounds.toIntRect(),
                    title = window.title?.toString(),
                    root = node,
                ),
            )
        }

        // Prefer the biggest real app window over tiny system overlays (Edge Panel etc.).
        val targetPackage = captured.firstOrNull { it.type == WindowType.APPLICATION }?.root?.packageName?.takeIf { it.isNotBlank() }
            ?: captured.firstOrNull()?.root?.packageName
            ?: foregroundPackage

        return InspectionSnapshot(
            capturedAt = System.currentTimeMillis(),
            targetPackage = targetPackage,
            activityClass = activityClass,
            appInfo = appInfo,
            windows = captured,
            device = device,
        )
    }

    @Suppress("LongParameterList", "LongMethod")
    private fun captureNode(
        node: AccessibilityNodeInfo,
        windowIndex: Int,
        depth: Int,
        parentUid: Int?,
        indexInParent: Int,
        counter: AtomicInteger,
    ): NodeSnapshot? {
        if (depth > MAX_DEPTH || counter.get() >= MAX_NODES) return null
        val uid = counter.getAndIncrement()
        val bounds = Rect()
        node.getBoundsInScreen(bounds)

        val children = ArrayList<NodeSnapshot>()
        val childCount = node.childCount
        for (i in 0 until childCount) {
            val child = node.getChild(i) ?: continue
            val snapshot = captureNode(child, windowIndex, depth + 1, uid, i, counter)
            if (snapshot != null) children.add(snapshot)
            recycle(child)
        }

        return NodeSnapshot(
            uid = uid,
            parentUid = parentUid,
            windowIndex = windowIndex,
            depth = depth,
            indexInParent = indexInParent,
            className = node.className?.toString().orEmpty().ifBlank { "View" },
            packageName = node.packageName?.toString().orEmpty(),
            viewId = node.viewIdResourceName,
            text = node.text?.toString(),
            contentDescription = node.contentDescription?.toString(),
            hint = node.hintText?.toString(),
            tooltip = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) node.tooltipText?.toString() else null,
            paneTitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) node.paneTitle?.toString() else null,
            stateDescription = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) node.stateDescription?.toString() else null,
            roleDescription = null,
            error = node.error?.toString(),
            uniqueId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) node.uniqueId else null,
            bounds = bounds.toIntRect(),
            visible = node.isVisibleToUser,
            enabled = node.isEnabled,
            clickable = node.isClickable,
            longClickable = node.isLongClickable,
            contextClickable = node.isContextClickable,
            focusable = node.isFocusable,
            focused = node.isFocused,
            scrollable = node.isScrollable,
            checkable = node.isCheckable,
            checked = node.isChecked,
            selected = node.isSelected,
            password = node.isPassword,
            editable = node.isEditable,
            multiLine = node.isMultiLine,
            textSelectionStart = node.textSelectionStart,
            textSelectionEnd = node.textSelectionEnd,
            inputType = node.inputType,
            maxTextLength = node.maxTextLength,
            minTextLength = -1,
            heading = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) node.isHeading else false,
            liveRegion = node.liveRegion,
            drawingOrder = node.drawingOrder,
            accessibilityFocused = node.isAccessibilityFocused,
            screenReaderFocusable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) node.isScreenReaderFocusable else false,
            showingHintText = node.isShowingHintText,
            textSelectable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                node.isTextSelectable
            } else {
                false
            },
            importantForAccessibility = node.isImportantForAccessibility,
            actions = node.actionList.map { action ->
                action.label?.toString()?.takeIf { it.isNotBlank() } ?: actionName(action.id)
            },
            extras = node.extras?.let(::extrasOf).orEmpty(),
            range = node.rangeInfo?.let {
                RangeSnapshot(it.type, it.current, it.min, it.max)
            },
            collection = node.collectionInfo?.let {
                CollectionSnapshot(it.rowCount, it.columnCount, it.isHierarchical, it.selectionMode)
            },
            collectionItem = node.collectionItemInfo?.let {
                CollectionItemSnapshot(
                    rowIndex = it.rowIndex,
                    rowSpan = it.rowSpan,
                    columnIndex = it.columnIndex,
                    columnSpan = it.columnSpan,
                    heading = it.isHeading,
                    selected = it.isSelected,
                )
            },
            children = children,
        )
    }

    private fun extrasOf(extras: android.os.Bundle): Map<String, String> {
        val map = LinkedHashMap<String, String>()
        extras.keySet().take(40).forEach { key ->
            map[key] = runCatching { extras.get(key)?.toString().orEmpty() }.getOrDefault("")
        }
        return map
    }

    private fun actionName(id: Int): String = when (id) {
        AccessibilityNodeInfo.ACTION_CLICK -> "click"
        AccessibilityNodeInfo.ACTION_LONG_CLICK -> "longClick"
        AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> "scrollForward"
        AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> "scrollBackward"
        AccessibilityNodeInfo.ACTION_FOCUS -> "focus"
        AccessibilityNodeInfo.ACTION_CLEAR_FOCUS -> "clearFocus"
        AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS -> "accessibilityFocus"
        AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS -> "clearAccessibilityFocus"
        AccessibilityNodeInfo.ACTION_SELECT -> "select"
        AccessibilityNodeInfo.ACTION_CLEAR_SELECTION -> "clearSelection"
        AccessibilityNodeInfo.ACTION_SET_SELECTION -> "setSelection"
        AccessibilityNodeInfo.ACTION_SET_TEXT -> "setText"
        AccessibilityNodeInfo.ACTION_COPY -> "copy"
        AccessibilityNodeInfo.ACTION_CUT -> "cut"
        AccessibilityNodeInfo.ACTION_PASTE -> "paste"
        AccessibilityNodeInfo.ACTION_EXPAND -> "expand"
        AccessibilityNodeInfo.ACTION_COLLAPSE -> "collapse"
        AccessibilityNodeInfo.ACTION_DISMISS -> "dismiss"
        else -> "action#$id"
    }

    @Suppress("DEPRECATION")
    private fun recycle(node: AccessibilityNodeInfo) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) node.recycle()
    }

    private fun Rect.toIntRect(): IntRect = IntRect(left, top, right, bottom)
}
