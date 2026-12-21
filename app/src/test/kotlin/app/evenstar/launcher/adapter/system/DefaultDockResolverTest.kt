package app.evenstar.launcher.adapter.system

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ResolveInfo
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.home.DockRole
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class DefaultDockResolverTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun handler(pkg: String) = ResolveInfo().apply {
        activityInfo = ActivityInfo().apply {
            packageName = pkg
            name = "$pkg.Main"
        }
    }

    @Test
    fun `resolves the app handling each role, skips roles nobody handles`() {
        shadowOf(context.packageManager)
            .addResolveInfoForIntent(Intent(Intent.ACTION_DIAL), handler("com.dialer"))

        assertEquals(mapOf(DockRole.PHONE to "com.dialer"), DefaultDockResolver(context).packages())
    }
}
