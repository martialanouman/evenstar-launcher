package app.evenstar.launcher.ui.home

import app.evenstar.domain.fakes.FakeClock
import java.time.Instant
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeViewModelTest {
    @Test
    fun `home state shows clock time`() {
        val vm = HomeViewModel(FakeClock(Instant.parse("2026-12-21T08:15:00Z")))
        assertEquals(LocalTime.of(9, 15), vm.state.value.time) // Europe/Paris
    }

    @Test
    fun `time is truncated to the minute`() {
        val vm = HomeViewModel(FakeClock(Instant.parse("2026-12-21T08:15:42Z")))
        assertEquals(LocalTime.of(9, 15), vm.state.value.time)
    }

    @Test
    fun `drawer opens and closes`() {
        val vm = HomeViewModel(FakeClock(Instant.parse("2026-12-21T08:15:00Z")))

        vm.onOpenDrawer()
        assertEquals(Overlay.Drawer, vm.overlay.value)

        vm.onCloseOverlay()
        assertEquals(Overlay.None, vm.overlay.value)
    }
}
