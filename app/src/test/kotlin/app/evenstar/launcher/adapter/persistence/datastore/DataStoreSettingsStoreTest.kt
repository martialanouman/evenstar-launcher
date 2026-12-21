package app.evenstar.launcher.adapter.persistence.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.evenstar.domain.contracts.SettingsStoreContract
import app.evenstar.domain.settings.SettingsStore
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DataStoreSettingsStoreTest : SettingsStoreContract() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dir = createTempDirectory().toFile()

    override fun newStore(): SettingsStore = DataStoreSettingsStore(
        PreferenceDataStoreFactory.create(scope = scope) { File(dir, "settings.preferences_pb") }
    )

    @After
    fun tearDown() {
        scope.cancel()
        dir.deleteRecursively()
    }
}
