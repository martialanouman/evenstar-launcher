package app.evenstar.domain.usage

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryLaunchEventStore
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PurgeOldLaunchEventsTest {
    // 10:00 à Paris.
    private val clock = FakeClock(Instant.parse("2026-12-21T09:00:00Z"), ZoneId.of("Europe/Paris"))
    private val store = InMemoryLaunchEventStore()
    private val purge = PurgeOldLaunchEvents(store, clock)
    private val key = AppKey("pkg.a", "Main", UserProfileKind.PERSONAL)

    private suspend fun recordAgo(d: Duration) = store.record(LaunchEvent(key, clock.now() - d))

    @Test
    fun `purge deletes events older than 30 days`() = runTest {
        recordAgo(Duration.ofDays(31))
        recordAgo(Duration.ofDays(29))

        purge()

        assertEquals(listOf(clock.now() - Duration.ofDays(29)), store.events.value.map { it.at })
    }

    @Test
    fun `purge runs at most once per local day`() = runTest {
        purge()
        recordAgo(Duration.ofDays(31))

        clock.advanceBy(Duration.ofHours(13)) // 23:00, même jour local
        purge()
        assertEquals(1, store.events.value.size)

        clock.advanceBy(Duration.ofHours(2)) // 01:00 le lendemain
        purge()
        assertEquals(0, store.events.value.size)
    }
}
