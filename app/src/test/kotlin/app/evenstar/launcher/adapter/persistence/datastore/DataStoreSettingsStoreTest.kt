package app.evenstar.launcher.adapter.persistence.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import app.evenstar.domain.contracts.SettingsStoreContract
import app.evenstar.domain.settings.SettingsStore
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DataStoreSettingsStoreTest : SettingsStoreContract() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dir = createTempDirectory().toFile()

    private fun dataStore() =
        PreferenceDataStoreFactory.create(scope = scope) { File(dir, "settings.preferences_pb") }

    override fun newStore(): SettingsStore = DataStoreSettingsStore(dataStore())

    @Test
    fun `an install that already has settings skips the first launch`() = runTest {
        // Réglages écrits par une version d'avant le premier lancement.
        val older = dataStore()
        older.edit { it[booleanPreferencesKey("dock_enabled")] = false }

        assertTrue(DataStoreSettingsStore(older).settings.first().onboardingDone)
    }

    @After
    fun tearDown() {
        scope.cancel()
        dir.deleteRecursively()
    }
}
