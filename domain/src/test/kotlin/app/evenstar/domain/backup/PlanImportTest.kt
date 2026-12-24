package app.evenstar.domain.backup

import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeBackupCodec
import app.evenstar.domain.fakes.InMemoryBackupFile
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PlanImportTest {
    private val codec = FakeBackupCodec()
    private val file = InMemoryBackupFile()
    private val catalog = FakeAppCatalog(installed("whatsapp", "gmail", "spotify", "youtube"))
    private val plan = PlanImport(file, codec, catalog)

    private suspend fun planOf(content: String): PlanResult {
        file.write("content://in", content)
        return plan("content://in")
    }

    @Test
    fun `everything installed is kept and summed up`() = runTest {
        val result = planOf(codec.encode(snapshot))

        assertEquals(PlanResult.Ready(ImportPlan(snapshot, ReplaceSummary(3, 2, 1, 1), 0)), result)
    }

    @Test
    fun `missing apps are skipped and counted`() = runTest {
        catalog.apps.value = installed("whatsapp", "spotify")

        val ready = planOf(codec.encode(snapshot)) as PlanResult.Ready

        assertEquals(2, ready.plan.missingApps)
        assertEquals(
            listOf(key("whatsapp"), key("spotify")),
            ready.plan.snapshot.favorites.map { it.key }
        )
        assertEquals(emptyList<Any>(), ready.plan.snapshot.pauseRules)
        assertEquals(ReplaceSummary(2, 2, 0, 1), ready.plan.replaces)
    }

    @Test
    fun `favorite of a profile missing from the file is skipped`() = runTest {
        val orphan = snapshot.copy(profiles = snapshot.profiles.take(1))

        val ready = planOf(codec.encode(orphan)) as PlanResult.Ready

        assertEquals(2, ready.plan.snapshot.favorites.size)
    }

    @Test
    fun `file without the default profile is corrupt`() = runTest {
        assertEquals(
            PlanResult.Corrupt,
            planOf(codec.encode(snapshot.copy(profiles = listOf(evening))))
        )
    }

    @Test
    fun `manual profile choice is not imported`() = runTest {
        val manual = snapshot.copy(
            settings = snapshot.settings.copy(
                manualProfile = app.evenstar.domain.profiles.ManualProfileChoice(
                    2,
                    java.time.LocalDateTime.MIN
                )
            )
        )

        val ready = planOf(codec.encode(manual)) as PlanResult.Ready

        assertEquals(null, ready.plan.snapshot.settings.manualProfile)
    }

    @Test
    fun `unreadable file gives Corrupt`() = runTest {
        assertEquals(PlanResult.Corrupt, planOf("{pas du json"))
        assertEquals(PlanResult.Corrupt, plan("content://absent"))
    }

    @Test
    fun `future version gives UnsupportedVersion`() = runTest {
        assertEquals(PlanResult.UnsupportedVersion(2), planOf("v2"))
    }
}
