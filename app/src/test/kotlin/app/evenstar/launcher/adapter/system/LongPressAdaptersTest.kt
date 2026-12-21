package app.evenstar.launcher.adapter.system

import android.app.Application
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.apps.AppShortcut
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowLauncherApps
import org.robolectric.shadows.ShadowRoleManager

@RunWith(RobolectricTestRunner::class)
class LongPressAdaptersTest {
    private val context: Application = ApplicationProvider.getApplicationContext()

    // ShortcutInfo.Builder prend le paquet du contexte.
    private val maps = AppKey(context.packageName, "Main", UserProfileKind.PERSONAL)

    private fun shortcut(
        id: String,
        label: String,
        rank: Int,
        activity: String = maps.activityName
    ) = ShortcutInfo.Builder(context, id)
        .setShortLabel(label)
        .setActivity(ComponentName(maps.packageName, activity))
        .setIntent(Intent(Intent.ACTION_VIEW))
        .setRank(rank)
        .build()

    @Test
    fun `lists the shortcuts of the pressed activity, by rank`() = runTest {
        val launcherApps = Shadow.extract<ShadowLauncherApps>(
            context.getSystemService(LauncherApps::class.java)
        )
        launcherApps.addDynamicShortcut(shortcut("work", "Travail", rank = 1))
        launcherApps.addDynamicShortcut(shortcut("home", "Domicile", rank = 0))
        launcherApps.addDynamicShortcut(shortcut("other", "Autre", 0, "Other"))

        assertEquals(
            listOf(AppShortcut("home", "Domicile", maps), AppShortcut("work", "Travail", maps)),
            LauncherAppsShortcuts(context, Dispatchers.Unconfined).shortcutsFor(maps)
        )
    }

    @Test
    fun `uninstall asks the system for the package`() {
        IntentUninstaller(context).requestUninstall(maps)

        val intent = shadowOf(context).nextStartedActivity
        assertEquals(Intent.ACTION_DELETE, intent.action)
        assertEquals("package:${maps.packageName}", intent.dataString)
    }

    @Test
    fun `home role follows the role manager`() {
        val role = RoleManagerHomeRole(context)
        assertFalse(role.isDefaultHome())

        Shadow.extract<ShadowRoleManager>(context.getSystemService(Context.ROLE_SERVICE))
            .addHeldRole(RoleManager.ROLE_HOME)

        assertTrue(role.isDefaultHome())
    }
}
