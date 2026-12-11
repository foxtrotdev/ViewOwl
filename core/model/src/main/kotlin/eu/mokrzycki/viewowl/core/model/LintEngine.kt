package eu.mokrzycki.viewowl.core.model

enum class LintSeverity { ERROR, WARNING, INFO }

data class LintIssue(
    val id: String,
    val nodeUid: Int?,
    val severity: LintSeverity,
    val title: String,
    val detail: String,
)

data class LintReport(
    val issues: List<LintIssue>,
    val nodeCount: Int,
) {
    val errorCount: Int get() = issues.count { it.severity == LintSeverity.ERROR }
    val warningCount: Int get() = issues.count { it.severity == LintSeverity.WARNING }
    val infoCount: Int get() = issues.count { it.severity == LintSeverity.INFO }
}

/**
 * Best-effort, offline checks based on accessibility metadata.
 * Contrast and font size are intentionally absent: Android does not expose them
 * to accessibility services without pixel analysis.
 */
object LintEngine {
    private const val MIN_TOUCH_DP = 48f
    private const val MAX_ISSUES = 250

    fun analyze(snapshot: InspectionSnapshot): LintReport {
        val issues = ArrayList<LintIssue>()
        val density = snapshot.device.density.coerceAtLeast(1f)
        val screen = IntRect(0, 0, snapshot.device.widthPx, snapshot.device.heightPx)
        val minTouchPx = MIN_TOUCH_DP * density

        val idGroups = LinkedHashMap<String, MutableList<NodeSnapshot>>()

        snapshot.allNodes.forEach { node ->
            node.viewId?.takeIf { it.isNotBlank() }?.let { id ->
                idGroups.getOrPut(id) { ArrayList() }.add(node)
            }
        }

        for (node in snapshot.allNodes) {
            if (!node.visible) continue

            if (node.clickable && !node.bounds.isEmpty &&
                (node.bounds.width < minTouchPx || node.bounds.height < minTouchPx)
            ) {
                issues.add(
                    LintIssue(
                        id = "small-touch-${node.uid}",
                        nodeUid = node.uid,
                        severity = LintSeverity.WARNING,
                        title = "Small touch target",
                        detail = "%.1f x %.1f dp (recommended >= 48 dp)".format(
                            node.bounds.width / density,
                            node.bounds.height / density,
                        ),
                    ),
                )
            }

            if (node.isImageLike && node.contentDescription.isNullOrBlank() && node.text.isNullOrBlank()) {
                issues.add(
                    LintIssue(
                        id = "image-label-${node.uid}",
                        nodeUid = node.uid,
                        severity = LintSeverity.WARNING,
                        title = "Image without description",
                        detail = "${node.shortClass} has no contentDescription.",
                    ),
                )
            }

            if (node.clickable && !node.hasTextDeep()) {
                issues.add(
                    LintIssue(
                        id = "empty-click-${node.uid}",
                        nodeUid = node.uid,
                        severity = LintSeverity.WARNING,
                        title = "Clickable node without a label",
                        detail = "${node.shortClass}${node.shortId?.let { " #$it" } ?: ""} has no text, hint or contentDescription.",
                    ),
                )
            }

            if (node.password && !node.text.isNullOrEmpty()) {
                issues.add(
                    LintIssue(
                        id = "password-text-${node.uid}",
                        nodeUid = node.uid,
                        severity = LintSeverity.INFO,
                        title = "Password field exposes text",
                        detail = "Accessibility reports text for a password field; verify masking.",
                    ),
                )
            }

            if (!screen.contains(node.bounds) && !node.bounds.isEmpty) {
                issues.add(
                    LintIssue(
                        id = "outside-${node.uid}",
                        nodeUid = node.uid,
                        severity = LintSeverity.INFO,
                        title = "Node outside the screen",
                        detail = "Bounds ${node.bounds} exceed ${snapshot.device.widthPx}x${snapshot.device.heightPx}.",
                    ),
                )
            }

            if (node.visible && node.bounds.isEmpty) {
                issues.add(
                    LintIssue(
                        id = "zero-size-${node.uid}",
                        nodeUid = node.uid,
                        severity = LintSeverity.INFO,
                        title = "Visible node with zero size",
                        detail = "${node.shortClass}${node.shortId?.let { " #$it" } ?: ""} has empty bounds.",
                    ),
                )
            }

            if (node.editable && node.hint.isNullOrBlank() && node.text.isNullOrBlank()) {
                issues.add(
                    LintIssue(
                        id = "empty-field-${node.uid}",
                        nodeUid = node.uid,
                        severity = LintSeverity.INFO,
                        title = "Editable field without hint",
                        detail = "${node.shortClass}${node.shortId?.let { " #$it" } ?: ""} has no hint or placeholder.",
                    ),
                )
            }
        }

        idGroups.filterValues { it.size > 1 }.forEach { (id, nodes) ->
            issues.add(
                LintIssue(
                    id = "duplicate-id-$id",
                    nodeUid = nodes.first().uid,
                    severity = LintSeverity.WARNING,
                    title = "Duplicate view id",
                    detail = "$id is used by ${nodes.size} visible nodes.",
                ),
            )
        }

        val sorted = issues
            .sortedWith(
                compareBy<LintIssue> { it.severity.ordinal }
                    .thenBy { it.title }
                    .thenBy { it.nodeUid ?: Int.MAX_VALUE },
            )
            .take(MAX_ISSUES)

        return LintReport(issues = sorted, nodeCount = snapshot.nodeCount)
    }

    private fun NodeSnapshot.hasTextDeep(): Boolean =
        hasText || children.any { it.hasTextDeep() }
}
