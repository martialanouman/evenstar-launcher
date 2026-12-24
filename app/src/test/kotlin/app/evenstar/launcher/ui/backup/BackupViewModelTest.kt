package app.evenstar.launcher.ui.backup

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.backup.ApplyImport
import app.evenstar.domain.backup.BackupSnapshot
import app.evenstar.domain.backup.BackupWriter
import app.evenstar.domain.backup.ExportBackup
import app.evenstar.domain.backup.PlanImport
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeBackupCodec
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryBackupFile
import app.evenstar.domain.fakes.InMemoryFavoriteStore
import app.evenstar.domain.fakes.InMemoryKeywordStore
import app.evenstar.domain.fakes.InMemoryPauseRuleStore
import app.evenstar.domain.fakes.InMemoryProfileStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BackupViewModelTest {
    private val whatsapp =
        InstalledApp(AppKey("pkg.whatsapp", "Main", UserProfileKind.PERSONAL), "WhatsApp")
    private val gone = AppKey("pkg.gone", "Main", UserProfileKind.PERSONAL)
    private val codec = FakeBackupCodec()
    private val file = InMemoryBackupFile()
    private val favorites = InMemoryFavoriteStore()
    private val written = mutableListOf<BackupSnapshot>()
    private var writerFails = false
    private val writer = object : BackupWriter {
        override suspend fun replaceAll(snapshot: BackupSnapshot) {
            if (writerFails) error("disque plein")
            written += snapshot
        }
    }
    private val clock = FakeClock(Instant.parse("2026-12-21T10:00:00Z"))
    private val vm by lazy {
        BackupViewModel(
            ExportBackup(
                InMemorySettingsStore(),
                InMemoryProfileStore(),
                favorites,
                InMemoryPauseRuleStore(),
                InMemoryKeywordStore(),
                codec,
                file,
                clock
            ),
            PlanImport(file, codec, FakeAppCatalog(listOf(whatsapp))),
            ApplyImport(writer)
        )
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    /** Exporte deux favoris dont une app absente, puis ouvre le fichier comme à l'import. */
    private suspend fun exportedWithMissingApp(): String {
        favorites.add(whatsapp.key, DEFAULT_PROFILE_ID, Instant.EPOCH)
        favorites.add(gone, DEFAULT_PROFILE_ID, Instant.EPOCH)
        vm.onExport("content://out")
        return "content://out"
    }

    @Test
    fun `export reports success and proposes a dated name`() = runTest {
        exportedWithMissingApp()

        assertEquals(BackupStatus.Exported, vm.status.value)
        assertEquals("evenstar-2026-12-21.json", vm.suggestedName())
    }

    @Test
    fun `import shows a preview, then applies it once confirmed`() = runTest {
        vm.onImportFile(exportedWithMissingApp())
        val preview = vm.status.value as BackupStatus.Preview
        assertEquals(1, preview.plan.replaces.favorites)
        assertTrue(written.isEmpty())

        vm.onConfirmImport()

        assertEquals(listOf(preview.plan.snapshot), written)
        assertEquals(BackupStatus.Imported(missingApps = 1), vm.status.value)
    }

    @Test
    fun `cancelled preview writes nothing`() = runTest {
        vm.onImportFile(exportedWithMissingApp())

        vm.onDismiss()
        vm.onConfirmImport()

        assertTrue(written.isEmpty())
        assertEquals(BackupStatus.Idle, vm.status.value)
    }

    @Test
    fun `unreadable file and future version are refused`() = runTest {
        file.write("content://bad", "pas du json")
        vm.onImportFile("content://bad")
        assertEquals(BackupStatus.Corrupt, vm.status.value)

        file.write("content://new", "v2")
        vm.onImportFile("content://new")
        assertEquals(BackupStatus.UnsupportedVersion(2), vm.status.value)
    }

    @Test
    fun `failed write is reported`() = runTest {
        vm.onImportFile(exportedWithMissingApp())
        writerFails = true

        vm.onConfirmImport()

        assertEquals(BackupStatus.ImportFailed, vm.status.value)
    }
}
