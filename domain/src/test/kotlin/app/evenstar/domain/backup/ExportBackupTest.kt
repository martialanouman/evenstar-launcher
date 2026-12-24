package app.evenstar.domain.backup

import app.evenstar.domain.fakes.FakeBackupCodec
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryBackupFile
import app.evenstar.domain.fakes.InMemoryFavoriteStore
import app.evenstar.domain.fakes.InMemoryKeywordStore
import app.evenstar.domain.fakes.InMemoryPauseRuleStore
import app.evenstar.domain.fakes.InMemoryProfileStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ExportBackupTest {
    private val codec = FakeBackupCodec()
    private val file = InMemoryBackupFile()
    private val favorites = InMemoryFavoriteStore().apply { all.value = snapshot.favorites }
    private val export = ExportBackup(
        InMemorySettingsStore(snapshot.settings),
        InMemoryProfileStore(evening),
        favorites,
        InMemoryPauseRuleStore(snapshot.pauseRules),
        InMemoryKeywordStore(snapshot.keywords),
        codec,
        file,
        // 23:30 à Paris le 21, déjà le 22 en UTC : le nom suit l'heure locale.
        FakeClock(Instant.parse("2026-12-21T22:30:00Z"))
    )

    @Test
    fun `export writes every profile with its favorites`() = runTest {
        export("content://backup")

        assertEquals(
            DecodeResult.Ok(snapshot),
            codec.decode(file.files.getValue("content://backup"))
        )
    }

    @Test
    fun `suggested name is evenstar-2026-12-21 json`() {
        assertEquals("evenstar-2026-12-21.json", export.suggestedName())
    }
}
