package eu.mokrzycki.viewowl.core.model

/** Window types mirror AccessibilityWindowInfo constants, but stay Android-free. */
object WindowType {
    const val APPLICATION = 1
    const val INPUT_METHOD = 2
    const val SYSTEM = 3
    const val ACCESSIBILITY_OVERLAY = 4
    const val SPLIT_SCREEN_DIVIDER = 5
    const val MAGNIFICATION_OVERLAY = 6

    fun name(type: Int): String = when (type) {
        APPLICATION -> "application"
        INPUT_METHOD -> "input method"
        SYSTEM -> "system"
        ACCESSIBILITY_OVERLAY -> "accessibility overlay"
        SPLIT_SCREEN_DIVIDER -> "split screen divider"
        MAGNIFICATION_OVERLAY -> "magnification overlay"
        else -> "unknown ($type)"
    }
}

data class RangeSnapshot(
    val type: Int,
    val current: Float,
    val min: Float,
    val max: Float,
)

data class CollectionSnapshot(
    val rowCount: Int,
    val columnCount: Int,
    val hierarchical: Boolean,
    val selectionMode: Int,
)

data class CollectionItemSnapshot(
    val rowIndex: Int,
    val rowSpan: Int,
    val columnIndex: Int,
    val columnSpan: Int,
    val heading: Boolean,
    val selected: Boolean,
)

@Suppress("LongParameterList", "TooManyFunctions")
data class NodeSnapshot(
    val uid: Int,
    val parentUid: Int?,
    val windowIndex: Int,
    val depth: Int,
    val indexInParent: Int,
    val className: String,
    val packageName: String,
    val viewId: String?,
    val text: String?,
    val contentDescription: String?,
    val hint: String?,
    val tooltip: String?,
    val paneTitle: String?,
    val stateDescription: String?,
    val roleDescription: String?,
    val error: String?,
    val uniqueId: String?,
    val bounds: IntRect,
    val visible: Boolean,
    val enabled: Boolean,
    val clickable: Boolean,
    val longClickable: Boolean,
    val contextClickable: Boolean,
    val focusable: Boolean,
    val focused: Boolean,
    val scrollable: Boolean,
    val checkable: Boolean,
    val checked: Boolean,
    val selected: Boolean,
    val password: Boolean,
    val editable: Boolean,
    val multiLine: Boolean,
    val textSelectionStart: Int,
    val textSelectionEnd: Int,
    val inputType: Int,
    val maxTextLength: Int,
    val minTextLength: Int,
    val heading: Boolean,
    val liveRegion: Int,
    val drawingOrder: Int,
    val accessibilityFocused: Boolean,
    val screenReaderFocusable: Boolean,
    val showingHintText: Boolean,
    val textSelectable: Boolean,
    val importantForAccessibility: Boolean,
    val actions: List<String>,
    val extras: Map<String, String>,
    val range: RangeSnapshot?,
    val collection: CollectionSnapshot?,
    val collectionItem: CollectionItemSnapshot?,
    val children: List<NodeSnapshot>,
) {
    val area: Int get() = bounds.area
    val shortClass: String get() = className.substringAfterLast('.')
    val shortId: String? get() = viewId?.takeIf { it.isNotBlank() }?.substringAfterLast('/')
    val textOrDescription: String?
        get() = text?.takeIf { it.isNotBlank() } ?: contentDescription?.takeIf { it.isNotBlank() }
    val label: String
        get() = textOrDescription
            ?: hint?.takeIf { it.isNotBlank() }
            ?: shortId
            ?: shortClass

    val hasText: Boolean
        get() = !text.isNullOrBlank() || !contentDescription.isNullOrBlank() || !hint.isNullOrBlank()

    val isImageLike: Boolean
        get() = className.contains("ImageView", ignoreCase = true) ||
            className.contains("ImageButton", ignoreCase = true)
}

data class WindowSnapshot(
    val index: Int,
    val id: Int,
    val type: Int,
    val typeName: String,
    val layer: Int,
    val active: Boolean,
    val focused: Boolean,
    val accessibilityFocused: Boolean,
    val bounds: IntRect,
    val title: String?,
    val root: NodeSnapshot?,
) {
    val nodeCount: Int
        get() {
            var count = 0
            root?.forEachNode { count++ }
            return count
        }
}

data class AppInfo(
    val packageName: String,
    val label: String?,
    val versionName: String?,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val firstInstallTime: Long,
    val lastUpdateTime: Long,
    val installer: String?,
    val permissions: List<String>,
)

data class DeviceInfo(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val androidRelease: String,
    val sdkInt: Int,
    val density: Float,
    val widthPx: Int,
    val heightPx: Int,
    val locale: String,
    val fontScale: Float = 1f,
    val darkMode: Boolean = false,
    val rtl: Boolean = false,
)

data class InspectionSnapshot(
    val capturedAt: Long,
    val targetPackage: String?,
    val activityClass: String?,
    val appInfo: AppInfo?,
    val windows: List<WindowSnapshot>,
    val device: DeviceInfo,
    val screenshotPath: String? = null,
) {
    val index: Map<Int, NodeSnapshot> by lazy {
        val map = LinkedHashMap<Int, NodeSnapshot>()
        windows.forEach { window -> window.root?.forEachNode { map[it.uid] = it } }
        map
    }

    val allNodes: List<NodeSnapshot> by lazy { index.values.toList() }

    val nodeCount: Int get() = index.size

    val targetWindow: WindowSnapshot?
        get() = windows.firstOrNull { it.type == WindowType.APPLICATION } ?: windows.firstOrNull()

    val targetRoot: NodeSnapshot? get() = targetWindow?.root

    fun findNode(uid: Int?): NodeSnapshot? = uid?.let(index::get)

    fun pathTo(uid: Int): List<NodeSnapshot> {
        val path = ArrayList<NodeSnapshot>()
        var current = index[uid]
        var guard = 0
        while (current != null && guard++ < 64) {
            path.add(current)
            current = current.parentUid?.let(index::get)
        }
        return path.asReversed()
    }

    fun withScreenshot(path: String?): InspectionSnapshot = copy(screenshotPath = path)

    fun matchesScreen(other: InspectionSnapshot): Boolean =
        targetPackage == other.targetPackage &&
            activityClass == other.activityClass &&
            device.widthPx == other.device.widthPx &&
            device.heightPx == other.device.heightPx &&
            windows == other.windows
}

fun NodeSnapshot.forEachNode(action: (NodeSnapshot) -> Unit) {
    action(this)
    for (child in children) child.forEachNode(action)
}
