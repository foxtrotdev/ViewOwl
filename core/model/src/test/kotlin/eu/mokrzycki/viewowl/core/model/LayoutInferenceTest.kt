package eu.mokrzycki.viewowl.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutInferenceTest {
    @Test
    fun `detects vertical stack`() {
        val parent = testNode(
            uid = 1,
            bounds = IntRect(0, 0, 1000, 1000),
            children = listOf(
                testNode(2, IntRect(100, 0, 900, 90), depth = 1, parentUid = 1),
                testNode(3, IntRect(100, 100, 900, 190), depth = 1, parentUid = 1),
                testNode(4, IntRect(100, 200, 900, 290), depth = 1, parentUid = 1),
            ),
        )

        val guess = LayoutInference.infer(parent, density = 2f)

        assertEquals("Vertical stack", guess.kind)
        assertTrue(guess.confidence > 0.7f)
    }

    @Test
    fun `detects horizontal row`() {
        val parent = testNode(
            uid = 1,
            bounds = IntRect(0, 0, 1000, 200),
            children = listOf(
                testNode(2, IntRect(0, 50, 90, 150), depth = 1, parentUid = 1),
                testNode(3, IntRect(100, 50, 190, 150), depth = 1, parentUid = 1),
                testNode(4, IntRect(200, 50, 290, 150), depth = 1, parentUid = 1),
            ),
        )

        assertEquals("Horizontal row", LayoutInference.infer(parent, 2f).kind)
    }

    @Test
    fun `detects overlapping children`() {
        val parent = testNode(
            uid = 1,
            bounds = IntRect(0, 0, 500, 500),
            children = listOf(
                testNode(2, IntRect(0, 0, 300, 300), depth = 1, parentUid = 1),
                testNode(3, IntRect(100, 100, 400, 400), depth = 1, parentUid = 1),
            ),
        )

        assertEquals("Overlapping / frame-like", LayoutInference.infer(parent, 2f).kind)
    }

    @Test
    fun `uses class name for LinearLayout`() {
        val parent = testNode(
            uid = 1,
            bounds = IntRect(0, 0, 500, 500),
            className = "android.widget.LinearLayout",
            children = listOf(
                testNode(2, IntRect(0, 0, 200, 200), depth = 1, parentUid = 1),
                testNode(3, IntRect(200, 0, 400, 200), depth = 1, parentUid = 1),
            ),
        )

        val guess = LayoutInference.infer(parent, 2f)

        assertTrue(guess.kind.startsWith("LinearLayout"))
        assertEquals(0.95f, guess.confidence)
    }
}
