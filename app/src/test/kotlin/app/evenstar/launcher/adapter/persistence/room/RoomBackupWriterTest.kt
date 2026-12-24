package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.backup.BackupSnapshot
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.InMemoryProfileStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.favorites.Favorite
import app.evenstar.domain.pause.PauseRule
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Settings
import app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase.Companion.evenstar
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomBackupWriterTest {
    private val db = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        EvenstarDatabase::class.java
    ).evenstar().build()
    private val profiles = RoomProfileStore(db.profileDao())
    private val favorites = RoomFavoriteStore(db.favoriteDao())
    private val pauseRules = RoomPauseRuleStore(db.pauseDao())
    private val keywords = RoomKeywordStore(db.searchDao())
    private val settings = InMemorySettingsStore()
    private val writer = RoomBackupWriter(db, profiles, favorites, pauseRules, keywords, settings)

    private fun key(name: String) = AppKey("pkg.$name", "Main", UserProfileKind.PERSONAL)

    private val evening = InMemoryProfileStore.DEFAULT.copy(id = 5, name = "Soir")
    private val snapshot = BackupSnapshot(
        Settings(accent = Accent.CORAL),
        listOf(InMemoryProfileStore.DEFAULT, evening),
        listOf(
            Favorite(key("whatsapp"), DEFAULT_PROFILE_ID, Instant.ofEpochMilli(1)),
            Favorite(key("spotify"), 5, Instant.ofEpochMilli(2))
        ),
        listOf(PauseRule(key("youtube"), active = true)),
        listOf(Keyword("d", "https://duckduckgo.com/?q={q}", "DuckDuckGo"))
    )

    private suspend fun current() = BackupSnapshot(
        settings.settings.first(),
        profiles.profiles().first(),
        profiles.profiles().first().flatMap { favorites.favorites(it.id).first() },
        pauseRules.rules.first(),
        keywords.keywords.first()
    )

    @Test
    fun `import replaces everything`() = runTest {
        favorites.add(key("gmail"), DEFAULT_PROFILE_ID, Instant.EPOCH)
        pauseRules.set(PauseRule(key("tiktok"), active = true))

        writer.replaceAll(snapshot)

        assertEquals(snapshot, current())
    }

    @Test
    fun `import never brings the first launch back`() = runTest {
        settings.update { it.copy(onboardingDone = true) }

        writer.replaceAll(snapshot)

        assertTrue(settings.settings.first().onboardingDone)
    }

    @Test
    fun `failure during apply leaves data unchanged`() = runTest {
        favorites.add(key("gmail"), DEFAULT_PROFILE_ID, Instant.EPOCH)
        val before = current()
        // Le favori du profil 99 viole la clé étrangère après l'écriture des premiers favoris.
        val broken = snapshot.copy(
            favorites = snapshot.favorites + Favorite(key("x"), 99, Instant.EPOCH)
        )

        val failed = runCatching { writer.replaceAll(broken) }.isFailure

        assertTrue(failed)
        assertEquals(before, current())
    }

    @After
    fun close() = db.close()
}
