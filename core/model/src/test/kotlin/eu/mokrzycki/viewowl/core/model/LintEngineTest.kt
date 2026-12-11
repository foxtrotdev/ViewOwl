package eu.mokrzycki.viewowl.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LintEngineTest {
    @Test
    fun `flags small clickable targets`() {
        val small = testNode(
            uid = 1,
            bounds = IntRect(0, 0, 30, 30),
            clickable = true,
            text = "OK",
        )
        val report = LintEngine.analyze(testSnapshot(listOf(testWindow(root = small))))

        assertTrue(report.issues.any { it.id == "small-touch-1" })
    }

    @Test
    fun `flags image without description`() {
        val image = testNode(
            uid = 2,
            bounds = IntRect(0, 0, 200, 200),
            className = "android.widget.ImageView",
        )
        val report = LintEngine.analyze(testSnapshot(listOf(testWindow(root = image))))

        assertTrue(report.issues.any { it.id == "image-label-2" })
    }

    @Test
    fun `flags duplicate view ids`() {
        val first = testNode(1, IntRect(0, 0, 100, 100), viewId = "com.example:id/row")
        val second = testNode(2, IntRect(0, 100, 100, 200), viewId = "com.example:id/row")
        val snapshot = testSnapshot(listOf(testWindow(root = first)))
        val withSecond = snapshot.copy(
            windows = listOf(
                testWindow(
                    root = first.copy(
                        children = listOf(second.copy(parentUid = first.uid, depth = 1)),
                    ),
                ),
            ),
        )

        val report = LintEngine.analyze(withSecond)

        assertTrue(report.issues.any { it.id == "duplicate-id-com.example:id/row" })
    }

    @Test
    fun `does not flag a clean labelled button`() {
        val button = testNode(
            uid = 1,
            bounds = IntRect(100, 100, 300, 300),
            className = "android.widget.Button",
            text = "Continue",
            clickable = true,
        )
        val report = LintEngine.analyze(testSnapshot(listOf(testWindow(root = button))))

        assertEquals(0, report.issues.size)
    }

    @Test
    fun `does not flag a clickable container with a labelled descendant`() {
        val label = testNode(
            uid = 3,
            bounds = IntRect(20, 20, 200, 80),
            text = "Wi-Fi",
            depth = 2,
            parentUid = 2,
        )
        val inner = testNode(
            uid = 2,
            bounds = IntRect(10, 10, 300, 100),
            depth = 1,
            parentUid = 1,
            children = listOf(label),
        )
        val row = testNode(
            uid = 1,
            bounds = IntRect(0, 0, 320, 120),
            clickable = true,
            children = listOf(inner),
        )
        val report = LintEngine.analyze(testSnapshot(listOf(testWindow(root = row))))

        assertTrue(report.issues.none { it.id == "empty-click-1" })
    }

    @Test
    fun `keeps error and warning ordering deterministic`() {
        val image = testNode(
            uid = 1,
            bounds = IntRect(0, 0, 200, 200),
            className = "android.widget.ImageView",
        )
        val outside = testNode(2, IntRect(2000, 2000, 2100, 2100), text = "far")
        val snapshot = testSnapshot(listOf(testWindow(root = image)))
        val combined = snapshot.copy(
            windows = listOf(
                testWindow(
                    root = image.copy(children = listOf(outside.copy(parentUid = 1, depth = 1))),
                ),
            ),
        )

        val report = LintEngine.analyze(combined)

        val warningIndex = report.issues.indexOfFirst { it.severity == LintSeverity.WARNING }
        val infoIndex = report.issues.indexOfFirst { it.severity == LintSeverity.INFO }
        assertTrue(warningIndex >= 0 && infoIndex >= 0 && warningIndex < infoIndex)
    }
}
