package app.evenstar.launcher.adapter.system

import android.app.Application
import android.app.SearchManager
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ResolveInfo
import android.net.Uri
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

    @Test
    fun `keyword opens its address with the encoded query`() {
        IntentExternalActions(context).openKeyword(
            "https://www.youtube.com/results?search_query={q}",
            "lofi & café"
        )

        assertEquals(
            "https://www.youtube.com/results?search_query=lofi+%26+caf%C3%A9",
            shadowOf(context).nextStartedActivity.dataString
        )
    }

    @Test
    fun `copies text to the clipboard`() {
        IntentExternalActions(context).copyToClipboard("32797,85")

        val clip = context.getSystemService(ClipboardManager::class.java).primaryClip!!
        assertEquals("32797,85", clip.getItemAt(0).text)
    }

    @Test
    fun `web search asks Android for a search app`() {
        IntentExternalActions(context).webSearch("météo Abidjan")

        val started = shadowOf(context).nextStartedActivity
        assertEquals(Intent.ACTION_WEB_SEARCH, started.action)
        assertEquals("météo Abidjan", started.getStringExtra(SearchManager.QUERY))
    }

    @Test
    fun `web search falls back to the browser without a search app`() {
        val browser = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/search?q=m%C3%A9t%C3%A9o%20Abidjan")
        )
        val info = ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                packageName = "browser"
                name = "Browser"
            }
        }
        shadowOf(context.packageManager).addResolveInfoForIntent(browser, info)
        shadowOf(context).checkActivities(true)

        IntentExternalActions(context).webSearch("météo Abidjan")

        assertEquals(browser.data, shadowOf(context).nextStartedActivity.data)
    }

    @Test
    fun `dial prefills the number`() {
        IntentExternalActions(context).dial("+225 07 00 00 00 01")

        val dial = shadowOf(context).nextStartedActivity
        assertEquals(Intent.ACTION_DIAL, dial.action)
        assertEquals("+225 07 00 00 00 01", dial.data!!.schemeSpecificPart)
    }

    @Test
    fun `sms opens a message to the number`() {
        IntentExternalActions(context).sms("+225 07 00 00 00 01")

        val sms = shadowOf(context).nextStartedActivity
        assertEquals(Intent.ACTION_SENDTO, sms.action)
        assertEquals("smsto:+225 07 00 00 00 01", Uri.decode(sms.dataString))
    }

    @Test
    fun `missing settings screen falls back to the settings home`() {
        shadowOf(context).checkActivities(true)
        val home = Intent(Settings.ACTION_SETTINGS)
        val info = ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                packageName = "settings"
                name = "Settings"
            }
        }
        shadowOf(context.packageManager).addResolveInfoForIntent(home, info)

        IntentExternalActions(context).openSystemSetting("android.settings.MISSING")

        assertEquals(Settings.ACTION_SETTINGS, shadowOf(context).nextStartedActivity.action)
    }

    @Test
    fun `app details open Evenstar's page in Android settings`() {
        IntentExternalActions(context).openAppDetails()

        val started = shadowOf(context).nextStartedActivity
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, started.action)
        assertEquals(context.packageName, started.data!!.schemeSpecificPart)
    }
}
