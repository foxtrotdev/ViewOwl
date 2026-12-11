package eu.mokrzycki.viewowl.core.data

import kotlinx.coroutines.flow.StateFlow

/**
 * Implemented by the accessibility module. Kept here so feature modules never
 * depend on the service module directly.
 */
interface InspectorController {
    val connected: StateFlow<Boolean>

    fun startPick(delayMs: Long = 0)
    fun setBubbleVisible(visible: Boolean)
    fun refreshBubble()
}
