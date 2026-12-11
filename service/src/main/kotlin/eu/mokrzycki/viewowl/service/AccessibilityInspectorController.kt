package eu.mokrzycki.viewowl.service

import android.os.Handler
import android.os.Looper
import eu.mokrzycki.viewowl.core.data.InspectorController
import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccessibilityInspectorController @Inject constructor() : InspectorController {
    private val _connected = MutableStateFlow(false)
    override val connected: StateFlow<Boolean> = _connected.asStateFlow()

    private val handler = Handler(Looper.getMainLooper())
    private var service: InspectorAccessibilityService? = null

    fun attach(target: InspectorAccessibilityService) {
        service = target
        _connected.value = true
    }

    fun detach(target: InspectorAccessibilityService) {
        if (service === target) {
            service = null
            _connected.value = false
        }
    }

    override fun startPick(delayMs: Long) {
        val target = service ?: return
        if (delayMs <= 0) {
            target.startPick()
        } else {
            handler.postDelayed({
                if (service === target) target.startPick()
            }, delayMs)
        }
    }

    override fun setBubbleVisible(visible: Boolean) {
        service?.setBubbleVisible(visible)
    }

    override fun refreshBubble() {
        service?.refreshBubble()
    }

    override suspend fun captureLive(): InspectionSnapshot =
        checkNotNull(service) {
            "The accessibility service is disconnected. Open ViewOwl DEBUG and follow the setup instructions."
        }.captureLive()
}
