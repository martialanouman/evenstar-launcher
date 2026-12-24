package app.evenstar.launcher.adapter.pause

import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.pause.Interception
import app.evenstar.domain.pause.PauseRule
import app.evenstar.launcher.EvenstarApplication
import app.evenstar.launcher.MainActivity
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.pause.PauseViewModel
import java.time.Duration
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowLooper
import org.xmlpull.v1.XmlPullParser

@RunWith(RobolectricTestRunner::class)
class PauseEverywhereTest {
    private val app: EvenstarApplication = ApplicationProvider.getApplicationContext()
    private val container = app.container
    private val facebook = AppKey("pkg.facebook", "Main", UserProfileKind.PERSONAL)

    private fun <T> eventually(read: () -> T?): T? {
        repeat(ATTEMPTS) {
            ShadowLooper.idleMainLooper()
            read()?.let { return it }
            Thread.sleep(WAIT_MILLIS)
        }
        return null
    }

    @Test
    fun `config forbids window content`() {
        val xml = app.resources.getXml(R.xml.pause_accessibility)
        while (xml.next() != XmlPullParser.START_TAG) Unit
        val ns = "http://schemas.android.com/apk/res/android"

        assertEquals("false", xml.getAttributeValue(ns, "canRetrieveWindowContent"))
        assertEquals(
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            xml.getAttributeIntValue(ns, "accessibilityEventTypes", 0)
        )
    }

    @Test
    fun `service forwards package and opens the pause over the app`() {
        runBlocking { container.pauseRules.set(PauseRule(facebook, active = true)) }
        val service = Robolectric.setupService(PauseAccessibilityService::class.java)

        service.onAccessibilityEvent(
            AccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED).apply {
                packageName = "pkg.facebook"
            }
        )

        val started = eventually { shadowOf(app).nextStartedActivity }
        assertEquals(MainActivity::class.java.name, started?.component?.className)
        assertEquals(facebook, container.pauseOverlay.take()?.key)
    }

    @Test
    fun `main activity opens the pending pause once`() {
        // Cercle de respiration fixe : animé, il dessine sans fin et sature la mémoire des tests.
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        container.pauseOverlay.show(Interception(facebook, Duration.ofSeconds(5)))

        Robolectric.buildActivity(MainActivity::class.java).setup().use { controller ->
            val vm = ViewModelProvider(controller.get())[PauseViewModel::class.java]
            assertEquals(facebook, eventually { vm.state.value }?.key)
            assertNull(container.pauseOverlay.take())
        }
    }

    private companion object {
        const val ATTEMPTS = 50
        const val WAIT_MILLIS = 20L
    }
}
