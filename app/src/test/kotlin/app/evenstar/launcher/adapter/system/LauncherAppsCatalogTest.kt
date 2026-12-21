package app.evenstar.launcher.adapter.system

import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.common.UserProfileKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

@RunWith(RobolectricTestRunner::class)
class LauncherAppsCatalogTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val personal = Process.myUserHandle()
    private val work = UserHandle.getUserHandleForUid(WORK_USER_ID * PER_USER_RANGE)

    private fun catalog() =
        LauncherAppsCatalog(context, CoroutineScope(Dispatchers.Unconfined), Dispatchers.Unconfined)

    private fun install(pkg: String, user: UserHandle) =
        shadowOf(launcherApps).addActivity(user, activityInfo(pkg, user))

    @Test
    fun `lists launcher activities of all profiles`() {
        shadowOf(context.getSystemService(UserManager::class.java))
            .addProfile(0, WORK_USER_ID, "travail", 0)
        install("app.notes", personal)
        install("app.agenda", personal)
        install("app.slack", work)

        val apps = catalog().apps.value

        assertEquals(3, apps.size)
        assertEquals(
            UserProfileKind.WORK,
            apps.single {
                it.key.packageName == "app.slack"
            }.key.profile
        )
        assertEquals("app.notes", apps.single { it.key.packageName == "app.notes" }.label)
    }

    @Test
    fun `emits again when a package is added`() {
        val catalog = catalog()
        install("app.notes", personal)

        shadowOf(launcherApps).notifyPackageAdded("app.notes")
        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(listOf("app.notes"), catalog.apps.value.map { it.key.packageName })
    }

    @Test
    fun `emits again when a package is removed`() {
        install("app.notes", personal)
        install("app.agenda", personal)
        val catalog = catalog()

        shadowOf(launcherApps).notifyPackageRemoved("app.notes")
        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(listOf("app.agenda"), catalog.apps.value.map { it.key.packageName })
    }

    @Test
    fun `reports removed packages`() {
        val catalog = catalog()
        val removed = mutableListOf<String>()
        val collector = CoroutineScope(Dispatchers.Unconfined)
        collector.launch { catalog.removedPackages.toList(removed) }

        shadowOf(launcherApps).notifyPackageRemoved("app.notes")
        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(listOf("app.notes"), removed)
        collector.cancel()
    }

    // LauncherActivityInfo n'a pas de constructeur public : même méthode que les tests de Robolectric (API 36+).
    private fun activityInfo(pkg: String, user: UserHandle): LauncherActivityInfo {
        val info = ActivityInfo().apply {
            packageName = pkg
            name = "$pkg.Main"
            nonLocalizedLabel = pkg
            applicationInfo = ApplicationInfo().also { it.packageName = pkg }
        }
        val internalClass = Class.forName("android.content.pm.LauncherActivityInfoInternal")
        val internal: Any = ReflectionHelpers.callConstructor(
            internalClass,
            ClassParameter.from(ActivityInfo::class.java, info),
            ClassParameter.from(Class.forName("android.content.pm.IncrementalStatesInfo"), null),
            ClassParameter.from(UserHandle::class.java, user),
            ClassParameter.from(Boolean::class.javaPrimitiveType, false)
        )
        return ReflectionHelpers.callConstructor(
            LauncherActivityInfo::class.java,
            ClassParameter.from(Context::class.java, context),
            ClassParameter.from(internalClass, internal)
        )
    }

    private companion object {
        const val WORK_USER_ID = 10
        const val PER_USER_RANGE = 100_000
    }
}
