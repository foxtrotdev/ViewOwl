package eu.mokrzycki.viewowl.core.inspection

import eu.mokrzycki.viewowl.core.model.AppInfo
import eu.mokrzycki.viewowl.core.model.DeviceInfo
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import eu.mokrzycki.viewowl.core.model.IntRect
import eu.mokrzycki.viewowl.core.model.LintEngine
import eu.mokrzycki.viewowl.core.model.LintIssue
import eu.mokrzycki.viewowl.core.model.NodeSnapshot
import eu.mokrzycki.viewowl.core.model.WindowSnapshot
import org.json.JSONArray
import org.json.JSONObject

object InspectionJsonExporter {
    fun export(snapshot: InspectionSnapshot, selectedUid: Int?): String {
        val root = JSONObject()
        root.put("tool", "ViewOwl")
        root.put("schema", 1)
        root.put("capturedAt", snapshot.capturedAt)
        root.put("targetPackage", snapshot.targetPackage)
        root.put("activityClass", snapshot.activityClass)
        root.put("selectedUid", selectedUid ?: JSONObject.NULL)
        root.put("screenshotPath", snapshot.screenshotPath ?: JSONObject.NULL)
        root.put("app", snapshot.appInfo?.toJson() ?: JSONObject.NULL)
        root.put("device", snapshot.device.toJson())
        root.put("nodeCount", snapshot.nodeCount)

        val windows = JSONArray()
        snapshot.windows.forEach { windows.put(it.toJson()) }
        root.put("windows", windows)

        val lint = JSONArray()
        LintEngine.analyze(snapshot).issues.forEach { lint.put(it.toJson()) }
        root.put("lint", lint)
        root.put(
            "limitations",
            JSONArray()
                .put("Android accessibility does not expose text color, font size or third-party string resource names.")
                .put("Layout is inferred from geometry; it is not the original layout XML.")
                .put("Secure windows (FLAG_SECURE) are not captured by screenshots."),
        )
        return root.toString(2)
    }

    private fun AppInfo.toJson(): JSONObject = JSONObject().apply {
        put("packageName", packageName)
        put("label", label ?: JSONObject.NULL)
        put("versionName", versionName ?: JSONObject.NULL)
        put("versionCode", versionCode)
        put("minSdk", minSdk)
        put("targetSdk", targetSdk)
        put("firstInstallTime", firstInstallTime)
        put("lastUpdateTime", lastUpdateTime)
        put("installer", installer ?: JSONObject.NULL)
        put("permissions", JSONArray(permissions))
    }

    private fun DeviceInfo.toJson(): JSONObject = JSONObject().apply {
        put("manufacturer", manufacturer)
        put("brand", brand)
        put("model", model)
        put("androidRelease", androidRelease)
        put("sdkInt", sdkInt)
        put("density", density.toDouble())
        put("widthPx", widthPx)
        put("heightPx", heightPx)
        put("locale", locale)
        put("fontScale", fontScale.toDouble())
        put("darkMode", darkMode)
        put("rtl", rtl)
    }

    private fun WindowSnapshot.toJson(): JSONObject = JSONObject().apply {
        put("index", index)
        put("id", id)
        put("type", type)
        put("typeName", typeName)
        put("layer", layer)
        put("active", active)
        put("focused", focused)
        put("accessibilityFocused", accessibilityFocused)
        put("bounds", bounds.toJson())
        put("title", title ?: JSONObject.NULL)
        put("root", root?.toJson() ?: JSONObject.NULL)
    }

    private fun NodeSnapshot.toJson(): JSONObject = JSONObject().apply {
        put("uid", uid)
        put("parentUid", parentUid ?: JSONObject.NULL)
        put("windowIndex", windowIndex)
        put("depth", depth)
        put("indexInParent", indexInParent)
        put("className", className)
        put("packageName", packageName)
        put("viewId", viewId ?: JSONObject.NULL)
        put("text", text ?: JSONObject.NULL)
        put("contentDescription", contentDescription ?: JSONObject.NULL)
        put("hint", hint ?: JSONObject.NULL)
        put("tooltip", tooltip ?: JSONObject.NULL)
        put("paneTitle", paneTitle ?: JSONObject.NULL)
        put("stateDescription", stateDescription ?: JSONObject.NULL)
        put("roleDescription", roleDescription ?: JSONObject.NULL)
        put("error", error ?: JSONObject.NULL)
        put("uniqueId", uniqueId ?: JSONObject.NULL)
        put("bounds", bounds.toJson())
        put("visible", visible)
        put("enabled", enabled)
        put("clickable", clickable)
        put("longClickable", longClickable)
        put("contextClickable", contextClickable)
        put("focusable", focusable)
        put("focused", focused)
        put("scrollable", scrollable)
        put("checkable", checkable)
        put("checked", checked)
        put("selected", selected)
        put("password", password)
        put("editable", editable)
        put("multiLine", multiLine)
        put("textSelectionStart", textSelectionStart)
        put("textSelectionEnd", textSelectionEnd)
        put("inputType", inputType)
        put("maxTextLength", maxTextLength)
        put("minTextLength", minTextLength)
        put("heading", heading)
        put("liveRegion", liveRegion)
        put("drawingOrder", drawingOrder)
        put("accessibilityFocused", accessibilityFocused)
        put("screenReaderFocusable", screenReaderFocusable)
        put("showingHintText", showingHintText)
        put("textSelectable", textSelectable)
        put("importantForAccessibility", importantForAccessibility)
        put("actions", JSONArray(actions))
        put("extras", JSONObject(extras))
        put(
            "range",
            range?.let {
                JSONObject()
                    .put("type", it.type)
                    .put("current", it.current.toDouble())
                    .put("min", it.min.toDouble())
                    .put("max", it.max.toDouble())
            } ?: JSONObject.NULL,
        )
        put(
            "collection",
            collection?.let {
                JSONObject()
                    .put("rowCount", it.rowCount)
                    .put("columnCount", it.columnCount)
                    .put("hierarchical", it.hierarchical)
                    .put("selectionMode", it.selectionMode)
            } ?: JSONObject.NULL,
        )
        put(
            "collectionItem",
            collectionItem?.let {
                JSONObject()
                    .put("rowIndex", it.rowIndex)
                    .put("rowSpan", it.rowSpan)
                    .put("columnIndex", it.columnIndex)
                    .put("columnSpan", it.columnSpan)
                    .put("heading", it.heading)
                    .put("selected", it.selected)
            } ?: JSONObject.NULL,
        )
        val childArray = JSONArray()
        children.forEach { childArray.put(it.toJson()) }
        put("children", childArray)
    }

    private fun IntRect.toJson(): JSONArray = JSONArray(listOf(left, top, right, bottom))

    private fun LintIssue.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("nodeUid", nodeUid ?: JSONObject.NULL)
        put("severity", severity.name)
        put("title", title)
        put("detail", detail)
    }
}
