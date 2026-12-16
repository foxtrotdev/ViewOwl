package eu.mokrzycki.viewowl.feature.inspector.overlay

import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.percentOffset
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import eu.mokrzycki.viewowl.core.designsystem.theme.ViewOwlTheme
import eu.mokrzycki.viewowl.core.model.DeviceInfo
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.core.model.IntRect
import eu.mokrzycki.viewowl.core.model.NodeSnapshot
import eu.mokrzycki.viewowl.core.model.WindowSnapshot
import eu.mokrzycki.viewowl.core.model.WindowType
import java.io.File
import java.io.FileOutputStream
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OverlayMeasureTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun singleSelectionShowsScreenMargins() {
        showOverlay()

        compose.onNodeWithText("Measure").performClick()
        compose.onNodeWithText("Done").assertExists()

        compose.onNodeWithTag("appPreview").performTouchInput { click(percentOffset(0.5f, 0.5f)) }

        val expected = "Screen margins in dp: top 381.0 dp, bottom 419.0 dp, left 152.4 dp, right 144.8 dp"
        compose.waitUntil(timeoutMillis = 5_000) {
            compose
                .onAllNodes(hasContentDescription(expected, substring = true), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose.onNode(hasContentDescription(expected, substring = true), useUnmergedTree = true).assertExists()
    }

    @Test
    fun measureDescribesBothAxisDistancesAfterTwoTaps() {
        showOverlay()

        compose.onNodeWithText("Measure").performClick()
        compose.onNodeWithText("Done").assertExists()

        // The item sits in the middle, the full-screen container is everything else.
        compose.onNodeWithTag("appPreview").performTouchInput { click(percentOffset(0.5f, 0.5f)) }
        compose.waitUntil(timeoutMillis = 5_000) {
            compose
                .onAllNodes(hasContentDescription("Screen margins in dp", substring = true), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose.onNodeWithTag("appPreview").performTouchInput { click(percentOffset(0.5f, 0.2f)) }
        compose.waitUntil(timeoutMillis = 5_000) {
            compose
                .onAllNodes(hasContentDescription("Edge distances in dp", substring = true), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        compose.onNode(hasContentDescription("Edge distances in dp", substring = true), useUnmergedTree = true).assertExists()
    }

    @Test
    fun twoElementsShowGapAndRemainingScreenMargins() {
        showOverlay(twoItemsSnapshot())

        compose.onNodeWithText("Measure").performClick()
        compose.onNodeWithText("Done").assertExists()

        compose.onNodeWithTag("appPreview").performTouchInput { click(percentOffset(0.5f, 0.2083f)) }
        compose.waitUntil(timeoutMillis = 5_000) {
            compose
                .onAllNodes(hasContentDescription("Screen margins in dp", substring = true), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose.onNodeWithTag("appPreview").performTouchInput { click(percentOffset(0.5f, 0.375f)) }
        compose.waitUntil(timeoutMillis = 5_000) {
            compose
                .onAllNodes(hasContentDescription("Edge distances in dp", substring = true), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose.onNode(hasContentDescription("Edge distances in dp", substring = true), useUnmergedTree = true).assertExists()
        compose.onNode(hasContentDescription("Screen margins in dp", substring = true), useUnmergedTree = true).assertExists()
    }

    @Test
    fun doneLeavesMeasureMode() {
        showOverlay()

        compose.onNodeWithText("Measure").performClick()
        compose.onNodeWithText("Done").performClick()

        compose.onNodeWithText("Measure").assertExists()
    }

    @Test
    fun showsScreenshotWhenCaptureHasImage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File(context.cacheDir, "overlay-preview-test.png")
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.RED)
        }
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()

        showOverlay(snapshot().copy(screenshotPath = file.absolutePath))

        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("Tap an element to inspect")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose.onNodeWithTag("appPreview").assertExists()
        file.delete()
    }

    @Test
    fun singleSelectionIgnoresNavigationBarInMargins() {
        showOverlay(navigationBarHeightPx = 126)

        compose.onNodeWithText("Measure").performClick()
        compose.onNodeWithTag("appPreview").performTouchInput { click(percentOffset(0.5f, 0.5f)) }

        val expected = "Screen margins in dp: top 381.0 dp, bottom 371.0 dp, left 152.4 dp, right 144.8 dp"
        compose.waitUntil(timeoutMillis = 5_000) {
            compose
                .onAllNodes(hasContentDescription(expected, substring = true), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose.onNode(hasContentDescription(expected, substring = true), useUnmergedTree = true).assertExists()
    }

    @Test
    fun tappingElementShowsElementSheetWithReport() {
        showOverlay()

        compose.onNodeWithTag("appPreview").performTouchInput { click(percentOffset(0.5f, 0.5f)) }

        compose.onNodeWithText("Item").assertExists()
        compose.onNodeWithText("More details").performClick()
        compose.onNodeWithText("ELEMENT").assertExists()
        compose.onNodeWithText("HIERARCHY").assertExists()
        compose.onNodeWithText("APP").assertDoesNotExist()
    }

    @Test
    fun appModeShowsAppOverviewWithoutSelection() {
        showOverlay()

        compose.onNodeWithText("App").performClick()

        compose.onNodeWithText("APPLICATION").assertExists()
        val list = compose.onNode(hasScrollAction())
        list.performScrollToNode(hasText("Open in Play Store"))
        compose.onNodeWithText("Open app info").assertExists()
        compose.onNodeWithText("Open in Play Store").assertExists()
        list.performScrollToNode(hasText("Copy issue summary"))
        compose.onNodeWithText("Copy issue summary").assertExists()
        compose.onNodeWithText("Copy device & display info").assertExists()
        compose.onNodeWithText("Copy ADB commands").assertDoesNotExist()
    }

    @Test
    fun copyingShowsConfirmationInsideOverlay() {
        showOverlay()

        compose.onNodeWithText("App").performClick()
        val list = compose.onNode(hasScrollAction())
        list.performScrollToNode(hasText("Copy issue summary"))
        compose.onNodeWithText("Copy issue summary").performClick()

        compose.onNodeWithText("Copied to clipboard").assertExists()
    }

    @Test
    fun fallsBackToWireframeWhenScreenshotCannotBeLoaded() {
        showOverlay(snapshot().copy(screenshotPath = "/nonexistent/missing.png"))

        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("Tap a box to inspect")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose.onNodeWithTag("appPreview").assertExists()
    }

    private fun showOverlay(
        snapshot: InspectionSnapshot = snapshot(),
        navigationBarHeightPx: Int = 0,
    ) {
        compose.setContent {
            ViewOwlTheme {
                InspectorOverlayContent(
                    snapshot = snapshot,
                    onSelected = {},
                    onOpenAppInfo = {},
                    onUninstall = {},
                    onCopyJson = {},
                    onShareJson = {},
                    onShareCapture = {},
                    onPickAgain = {},
                    onClose = {},
                    navigationBarHeightPx = navigationBarHeightPx,
                )
            }
        }
    }

    private fun snapshot(): InspectionSnapshot {
        val item = node(2, IntRect(400, 1000, 700, 1300), text = "Item", parent = 1, depth = 1)
        return snapshotWith(node(1, IntRect(0, 0, 1080, 2400), children = listOf(item)))
    }

    private fun twoItemsSnapshot(): InspectionSnapshot {
        val upper = node(2, IntRect(400, 400, 700, 600), text = "Upper", parent = 1, depth = 1)
        val lower = node(3, IntRect(400, 800, 700, 1000), text = "Lower", parent = 1, depth = 1)
        return snapshotWith(node(1, IntRect(0, 0, 1080, 2400), children = listOf(upper, lower)))
    }

    private fun snapshotWith(root: NodeSnapshot): InspectionSnapshot {
        return InspectionSnapshot(
            capturedAt = 1L,
            targetPackage = "com.example",
            activityClass = null,
            appInfo = null,
            windows = listOf(
                WindowSnapshot(
                    index = 0,
                    id = 1,
                    type = WindowType.APPLICATION,
                    typeName = WindowType.name(WindowType.APPLICATION),
                    layer = 0,
                    active = true,
                    focused = true,
                    accessibilityFocused = true,
                    bounds = IntRect(0, 0, 1080, 2400),
                    title = "test",
                    root = root,
                ),
            ),
            device = DeviceInfo("test", "test", "test", "14", 34, 2.625f, 1080, 2400, "en"),
        )
    }

    @Suppress("LongParameterList")
    private fun node(
        uid: Int,
        bounds: IntRect,
        text: String? = null,
        parent: Int? = null,
        depth: Int = 0,
        children: List<NodeSnapshot> = emptyList(),
    ) = NodeSnapshot(
        uid = uid,
        parentUid = parent,
        windowIndex = 0,
        depth = depth,
        indexInParent = 0,
        className = "android.widget.TextView",
        packageName = "com.example",
        viewId = null,
        text = text,
        contentDescription = null,
        hint = null,
        tooltip = null,
        paneTitle = null,
        stateDescription = null,
        roleDescription = null,
        error = null,
        uniqueId = null,
        bounds = bounds,
        visible = true,
        enabled = true,
        clickable = false,
        longClickable = false,
        contextClickable = false,
        focusable = false,
        focused = false,
        scrollable = false,
        checkable = false,
        checked = false,
        selected = false,
        password = false,
        editable = false,
        multiLine = false,
        textSelectionStart = 0,
        textSelectionEnd = 0,
        inputType = 0,
        maxTextLength = -1,
        minTextLength = -1,
        heading = false,
        liveRegion = 0,
        drawingOrder = 0,
        accessibilityFocused = false,
        screenReaderFocusable = false,
        showingHintText = false,
        textSelectable = false,
        importantForAccessibility = true,
        actions = emptyList(),
        extras = emptyMap(),
        range = null,
        collection = null,
        collectionItem = null,
        children = children,
    )
}
