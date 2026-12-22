package app.evenstar.launcher.adapter.system

import android.Manifest
import android.app.Application
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.permissions.PermissionStatus
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class ContactsContractSourceTest {
    private val context: Application = ApplicationProvider.getApplicationContext()
    private val source = ContactsContractSource(context, Dispatchers.Unconfined)

    @Test
    fun `permission follows Android`() {
        assertEquals(PermissionStatus.DENIED, source.permission())

        shadowOf(context).grantPermissions(Manifest.permission.READ_CONTACTS)

        assertEquals(PermissionStatus.GRANTED, source.permission())
    }
}
