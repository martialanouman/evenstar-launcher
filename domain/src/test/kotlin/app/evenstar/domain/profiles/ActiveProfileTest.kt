package app.evenstar.domain.profiles

import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryProfileStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ActiveProfileTest {
    // Lundi 21 décembre 2026, 17:00 à Paris.
    private val clock = FakeClock(Instant.parse("2026-12-21T16:00:00Z"))
    private val work = FavoriteProfile(
        2,
        "Travail",
        setOf(DayOfWeek.MONDAY),
        LocalTime.of(8, 0),
        LocalTime.of(18, 0),
        enabled = true
    )
    private val evening = FavoriteProfile(
        3,
        "Soir",
        DayOfWeek.entries.toSet(),
        LocalTime.of(19, 0),
        LocalTime.of(2, 0),
        enabled = true
    )
    private val active =
        ActiveProfile(InMemoryProfileStore(work, evening), InMemorySettingsStore(), clock)

    private suspend fun name() = active.profile.first().name

    @Test
    fun `profile is recomputed on refresh`() = runTest {
        val names = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            active.profile.collect { names += it.name }
        }

        clock.advanceBy(Duration.ofHours(2))
        assertEquals(listOf("Travail"), names)

        active.refresh()
        assertEquals(listOf("Travail", "Soir"), names)
    }

    @Test
    fun `chosen profile holds until the next slot`() = runTest {
        active.choose(evening.id)
        assertEquals("Soir", name())

        clock.advanceBy(Duration.ofHours(1))
        assertEquals("Tous les jours", name())
    }

    @Test
    fun `without automatic switching the current profile stays`() = runTest {
        active.setAutomatic(false)
        clock.advanceBy(Duration.ofHours(3))

        assertEquals("Travail", name())
    }

    @Test
    fun `automatic switching resumes the schedule at the next slot`() = runTest {
        active.setAutomatic(false)
        active.setAutomatic(true)
        clock.advanceBy(Duration.ofHours(3))

        assertEquals("Soir", name())
    }
}
