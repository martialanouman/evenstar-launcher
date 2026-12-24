package app.evenstar.launcher.adapter.backup

import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SafBackupFileTest {
    private val file =
        SafBackupFile(ApplicationProvider.getApplicationContext(), Dispatchers.Unconfined)

    @Test
    fun `written content is read back and replaces the old one`() = runTest {
        val uri = Uri.fromFile(File.createTempFile("evenstar", ".json")).toString()

        file.write(uri, "{\"long\":\"contenu plus long\"}")
        file.write(uri, "{}")

        assertEquals("{}", file.read(uri))
    }
}
