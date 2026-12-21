package app.evenstar.domain.fakes

import app.evenstar.domain.common.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

class FakeClock(var instant: Instant, val zoneId: ZoneId = ZoneId.of("Europe/Paris")) : Clock {
    override fun now(): Instant = instant

    override fun zone(): ZoneId = zoneId

    fun advanceBy(d: Duration) {
        instant += d
    }
}
