package eu.mokrzycki.viewowl.core.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveCaptureStabilityTest {
    @Test
    fun `rejects changed text and bounds in the same window and activity`() {
        val bounds = IntRect(0, 0, 200, 200)
        val label = testNode(2, IntRect(20, 20, 100, 60), text = "Before", parentUid = 1)
        val root = testNode(1, bounds, children = listOf(label))
        val window = testWindow(root = root)
        val original = testSnapshot(listOf(window))

        assertTrue(original.matchesScreen(original.copy(capturedAt = original.capturedAt + 1)))
        val changedText = window.copy(root = root.copy(children = listOf(label.copy(text = "After"))))
        assertFalse(original.matchesScreen(original.copy(windows = listOf(changedText))))
        val moved = window.copy(root = root.copy(children = listOf(label.copy(bounds = IntRect(20, 80, 100, 120)))))
        assertFalse(original.matchesScreen(original.copy(windows = listOf(moved))))
    }
}
