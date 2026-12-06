package com.pc.devlens.core.model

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
}
