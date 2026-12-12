package eu.mokrzycki.viewowl.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HitTesterTest {
    @Test
    fun `returns deepest smallest node under the point`() {
        val text = testNode(4, IntRect(220, 220, 380, 280), text = "Hello", depth = 3, parentUid = 3)
        val button = testNode(
            uid = 3,
            bounds = IntRect(200, 200, 400, 400),
            clickable = true,
            depth = 2,
            parentUid = 2,
            children = listOf(text),
        )
        val container = testNode(
            uid = 2,
            bounds = IntRect(100, 100, 900, 900),
            depth = 1,
            parentUid = 1,
            children = listOf(button),
        )
        val root = testNode(1, IntRect(0, 0, 1000, 2000), depth = 0, children = listOf(container))
        val snapshot = testSnapshot(listOf(testWindow(root = root)))

        val result = HitTester.findNodeAt(snapshot, 300, 250)

        assertEquals(4, result?.uid)
    }

    @Test
    fun `prefers the topmost window`() {
        val bottom = testNode(2, IntRect(0, 0, 1000, 2000), depth = 5)
        val top = testNode(1, IntRect(0, 0, 1000, 2000), depth = 0)
        val snapshot = testSnapshot(
            listOf(
                testWindow(index = 0, layer = 1, root = bottom),
                testWindow(index = 1, layer = 10, root = top),
            ),
        )

        assertEquals(1, HitTester.findNodeAt(snapshot, 500, 500)?.uid)
    }

    @Test
    fun `ignores invisible nodes and misses outside bounds`() {
        val hidden = testNode(1, IntRect(0, 0, 1000, 2000), visible = false)
        val snapshot = testSnapshot(listOf(testWindow(root = hidden)))

        assertNull(HitTester.findNodeAt(snapshot, 500, 500))
        assertNull(HitTester.findNodeAt(snapshot, 5000, 5000))
    }

    @Test
    fun `right and bottom edges are exclusive`() {
        val root = testNode(1, IntRect(0, 0, 100, 100))
        val snapshot = testSnapshot(listOf(testWindow(root = root)))

        assertEquals(1, HitTester.findNodeAt(snapshot, 99, 99)?.uid)
        assertNull(HitTester.findNodeAt(snapshot, 100, 100))
    }

    @Test
    fun `list row padding on the title and subtitle baselines selects the corresponding text`() {
        val snapshot = settingsList()

        assertEquals(22, HitTester.findNodeAt(snapshot, 900, 350)?.uid)
        assertEquals(22, HitTester.findNodeAt(snapshot, 1050, 350)?.uid)
        assertEquals(23, HitTester.findNodeAt(snapshot, 900, 410)?.uid)
        assertEquals(22, HitTester.findNodeAt(snapshot, 250, 350)?.uid)
        assertEquals(25, HitTester.findNodeAt(snapshot, 900, 530)?.uid)
    }

    @Test
    fun `a direct hit on a control wins and the space between rows stays on the list`() {
        val snapshot = settingsList()

        assertEquals(24, HitTester.findNodeAt(snapshot, 950, 341)?.uid)
        assertEquals(17, HitTester.findNodeAt(snapshot, 900, 464)?.uid)
        assertEquals(16, HitTester.findNodeAt(snapshot, 900, 480)?.uid)
    }

    @Test
    fun `keeps a clickable compound control even when decoration is the deepest hit`() {
        val snapshot = settingsList()

        assertEquals(24, HitTester.findNodeAt(snapshot, 958, 341)?.uid)
        assertEquals(24, HitTester.findNodeAt(snapshot, 940, 341)?.uid)
    }

    @Test
    fun `a tap in the gap beside a grid item still selects the grid`() {
        val label = testNode(3, IntRect(10, 10, 50, 40), text = "Row", depth = 2, parentUid = 2)
        val item = testNode(2, IntRect(0, 0, 100, 100), depth = 1, parentUid = 1, children = listOf(label))
        val grid = testNode(1, IntRect(0, 0, 200, 200), className = "GridView", children = listOf(item))
        val snapshot = testSnapshot(listOf(testWindow(root = grid)))

        assertEquals(1, HitTester.findNodeAt(snapshot, 180, 25)?.uid)
    }

    @Test
    fun `does not expand a text hit in a non-list layout`() {
        val snapshot = settingsList("android.widget.FrameLayout")

        assertEquals(21, HitTester.findNodeAt(snapshot, 900, 350)?.uid)
    }

    @Test
    fun `a generic scrollable form preserves its exact container selection`() {
        val layout = settingsList("android.widget.ScrollView")
        val window = layout.windows.single()
        val scrollView = requireNotNull(window.root).copy(scrollable = true)
        val snapshot = layout.copy(windows = listOf(window.copy(root = scrollView)))

        assertEquals(21, HitTester.findNodeAt(snapshot, 900, 350)?.uid)
    }

    @Test
    fun `a compact badge inside a row is selectable instead of falling back to the label`() {
        val badge = testNode(31, IntRect(120, 300, 180, 360), depth = 3, parentUid = 30)
        val title = testNode(32, IntRect(220, 310, 500, 350), text = "Kodeks cywilny", depth = 3, parentUid = 30)
        val row = testNode(30, IntRect(100, 280, 980, 380), depth = 2, parentUid = 29, children = listOf(badge, title))
        val item = testNode(29, IntRect(0, 280, 1080, 380), clickable = true, depth = 1, parentUid = 28, children = listOf(row))
        val list = testNode(
            28, IntRect(0, 0, 1080, 800), className = "androidx.recyclerview.widget.RecyclerView", children = listOf(item),
        )
        val snapshot = testSnapshot(listOf(testWindow(root = list)))

        assertEquals(31, HitTester.findNodeAt(snapshot, 150, 330)?.uid)
        assertEquals(32, HitTester.findNodeAt(snapshot, 400, 330)?.uid)
    }

    private fun settingsList(className: String = "androidx.recyclerview.widget.RecyclerView"): InspectionSnapshot {
        val title = testNode(22, IntRect(221, 321, 364, 378), text = "Internet", depth = 3, parentUid = 21)
        val subtitle = testNode(23, IntRect(221, 378, 413, 429), text = "AndroidWifi", depth = 3, parentUid = 21)
        val decoration = testNode(27, IntRect(934, 328, 947, 351), depth = 4, parentUid = 24)
        val toggle = testNode(
            24, IntRect(930, 322, 990, 360), clickable = true, depth = 3, parentUid = 21,
            children = listOf(decoration),
        )
        val row = testNode(
            21, IntRect(221, 279, 996, 471), depth = 2, parentUid = 17,
            children = listOf(title, subtitle, toggle),
        )
        val firstItem = testNode(
            17, IntRect(0, 279, 1080, 471), clickable = true, depth = 1, parentUid = 16, children = listOf(row),
        )
        val secondTitle = testNode(25, IntRect(221, 518, 316, 575), text = "SIMs", depth = 2, parentUid = 26)
        val secondItem = testNode(
            26, IntRect(0, 490, 1080, 650), clickable = true, depth = 1, parentUid = 16, children = listOf(secondTitle),
        )
        val list = testNode(
            16, IntRect(0, 279, 1080, 700), className = className, children = listOf(firstItem, secondItem),
        )
        return testSnapshot(listOf(testWindow(root = list)))
    }
}
