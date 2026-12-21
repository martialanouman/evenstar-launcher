package app.evenstar.launcher.ui.home

import android.os.Looper
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryLaunchEventStore
import app.evenstar.domain.usage.LaunchEvent
import app.evenstar.domain.usage.PurgeOldLaunchEvents
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class HomeViewModelTest {
    private val store = InMemoryLaunchEventStore()

    private fun vm(now: Instant): HomeViewModel {
        val clock = FakeClock(now)
        return HomeViewModel(clock, PurgeOldLaunchEvents(store, clock))
    }

    @Test
    fun `resume purges launches older than the usage window`() = runTest {
        val now = Instant.parse("2026-12-21T08:15:00Z")
        val key = AppKey("pkg.a", "Main", UserProfileKind.PERSONAL)
        store.record(LaunchEvent(key, now - Duration.ofDays(31)))

        vm(now).onResume()
        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(emptyList<LaunchEvent>(), store.events.value)
    }

    @Test
    fun `home state shows clock time`() {
        val vm = vm(Instant.parse("2026-12-21T08:15:00Z"))
        assertEquals(LocalTime.of(9, 15), vm.state.value.time) // Europe/Paris
    }

    @Test
    fun `time is truncated to the minute`() {
        val vm = vm(Instant.parse("2026-12-21T08:15:42Z"))
        assertEquals(LocalTime.of(9, 15), vm.state.value.time)
    }

    @Test
    fun `drawer opens and closes`() {
        val vm = vm(Instant.parse("2026-12-21T08:15:00Z"))

        vm.onOpenDrawer()
        assertEquals(Overlay.Drawer, vm.overlay.value)

        vm.onCloseOverlay()
        assertEquals(Overlay.None, vm.overlay.value)
    }
}
