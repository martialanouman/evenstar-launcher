package app.evenstar.domain.profiles

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryFavoriteStore
import app.evenstar.domain.fakes.InMemoryProfileStore
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SaveProfileTest {
    private val clock = FakeClock(Instant.parse("2026-12-21T16:00:00Z"))
    private val profiles = InMemoryProfileStore()
    private val favorites = InMemoryFavoriteStore()
    private val save = SaveProfile(profiles, favorites, clock)
    private val a = AppKey("pkg.a", "Main", UserProfileKind.PERSONAL)
    private val b = AppKey("pkg.b", "Main", UserProfileKind.PERSONAL)
    private val c = AppKey("pkg.c", "Main", UserProfileKind.PERSONAL)
    private val evening = InMemoryProfileStore.DEFAULT.copy(id = 0, name = "Soir")

    private suspend fun keys(id: Long) = favorites.favorites(id).first().map { it.key }.toSet()

    @Test
    fun `new profile is saved with its favorites`() = runTest {
        val id = save(evening, setOf(a, b))

        assertEquals("Soir", profiles.all.value.single { it.id == id }.name)
        assertEquals(setOf(a, b), keys(id))
    }

    @Test
    fun `favorites are added and removed to match the selection`() = runTest {
        val id = save(evening, setOf(a, b))
        favorites.add(a, DEFAULT_PROFILE_ID, clock.now())

        save(evening.copy(id = id), setOf(b, c))

        assertEquals(setOf(b, c), keys(id))
        assertEquals(setOf(a), keys(DEFAULT_PROFILE_ID))
    }

    @Test
    fun `kept favorites keep their date`() = runTest {
        val id = save(evening, setOf(a))
        clock.instant = clock.instant.plusSeconds(60)

        save(evening.copy(id = id), setOf(a, b))

        assertEquals(
            Instant.parse("2026-12-21T16:00:00Z"),
            favorites.all.value.first {
                it.key == a
            }.addedAt
        )
    }
}
