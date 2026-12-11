package eu.mokrzycki.viewowl.core.data

import kotlinx.coroutines.flow.StateFlow

data class BubblePosition(val x: Int, val y: Int)

interface SettingsRepository {
    val bubbleEnabled: StateFlow<Boolean>

    fun setBubbleEnabled(enabled: Boolean)
    fun bubblePosition(): BubblePosition
    fun setBubblePosition(x: Int, y: Int)
}
