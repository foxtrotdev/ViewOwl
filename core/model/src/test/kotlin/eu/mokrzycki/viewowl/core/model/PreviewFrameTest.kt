package eu.mokrzycki.viewowl.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PreviewFrameTest {
    @Test
    fun `selects a node near the bottom of a phone screenshot`() {
        val bottomNode = testNode(1, IntRect(60, 2110, 800, 2300))
        val snapshot = testSnapshot(listOf(testWindow(root = bottomNode)))
        val frame = PreviewFrame.fit(1080, 2400, 1080, 900)

        assertEquals(IntRect(337, 0, 742, 900), frame.bounds)
        val point = requireNotNull(frame.screenPoint(487f, 850f))
        assertEquals(bottomNode.uid, HitTester.findNodeAt(snapshot, point.x, point.y)?.uid)
    }

    @Test
    fun `fits the complete tablet screenshot and ignores touches in the margins`() {
        val frame = PreviewFrame.fit(2560, 1600, 1280, 1150)

        assertEquals(IntRect(0, 0, 1280, 800), frame.bounds)
        assertNull(frame.screenPoint(500f, -1f))
        assertNull(frame.screenPoint(500f, 800f))
        assertNull(frame.screenPoint(1280f, 500f))
        assertEquals(1270, frame.screenPoint(635f, 325f)?.x)
        assertEquals(650, frame.screenPoint(635f, 325f)?.y)
    }

    @Test
    fun `keeps a subpixel tap inside the last source pixel`() {
        val frame = PreviewFrame.fit(1080, 2400, 405, 900)

        assertEquals(1079, frame.screenPoint(404.9f, 899.9f)?.x)
        assertEquals(2399, frame.screenPoint(404.9f, 899.9f)?.y)
        assertNull(PreviewFrame.fit(1080, 2400, 0, 0).screenPoint(0f, 0f))
    }

    @Test
    fun `magnification keeps focus on a small node and picks it using the enlarged frame`() {
        val target = testNode(1, IntRect(880, 1160, 920, 1200))
        val snapshot = testSnapshot(listOf(testWindow(root = target)))
        val frame = PreviewFrame.fit(1080, 2400, 540, 1200)
            .magnify(paneWidth = 540, paneHeight = 1200, factor = 2f, anchor = PreviewFrame.ScreenPoint(900, 1180))

        assertEquals(IntRect(-450, -590, 630, 1810), frame.bounds)
        val point = requireNotNull(frame.screenPoint(466f, 606f))
        assertEquals(target.uid, HitTester.findNodeAt(snapshot, point.x, point.y)?.uid)
    }

    @Test
    fun `dragging a magnified preview reaches the bottom and clamps at the edge`() {
        val zoom = PreviewFrame.fit(1080, 2400, 540, 1200).magnify(540, 1200, 2f)
        val bottom = zoom.pan(paneWidth = 540, paneHeight = 1200, dx = -4000f, dy = -4000f)

        assertEquals(IntRect(-540, -1200, 540, 1200), bottom.bounds)
        assertEquals(PreviewFrame.ScreenPoint(1079, 2399), bottom.screenPoint(539.5f, 1199.5f))
        assertEquals(bottom.bounds, bottom.pan(540, 1200, 0f, -300f).bounds)
        assertEquals(-1190, bottom.pan(540, 1200, 0f, 10f).bounds.top)
    }
}
