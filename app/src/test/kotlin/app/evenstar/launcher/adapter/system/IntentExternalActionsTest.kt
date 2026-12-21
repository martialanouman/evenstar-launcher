package app.evenstar.launcher.adapter.system

import android.app.Application
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class IntentExternalActionsTest {
    private val context: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun `wellbeing falls back to settings when missing`() {
        IntentExternalActions(context).openDigitalWellbeing()

        assertEquals(Settings.ACTION_SETTINGS, shadowOf(context).nextStartedActivity.action)
    }
}
