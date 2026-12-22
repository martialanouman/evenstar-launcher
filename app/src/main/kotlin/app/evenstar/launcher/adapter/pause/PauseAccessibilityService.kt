package app.evenstar.launcher.adapter.pause

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import app.evenstar.launcher.EvenstarApplication
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** « Pause partout » : ne lit que le paquet de la fenêtre au premier plan, jamais son contenu. */
class PauseAccessibilityService : AccessibilityService() {
    private val scope = MainScope()

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: return
        val container = (application as EvenstarApplication).container
        scope.launch {
            container.shouldInterceptForeground(packageName)?.let(container.pauseOverlay::show)
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
