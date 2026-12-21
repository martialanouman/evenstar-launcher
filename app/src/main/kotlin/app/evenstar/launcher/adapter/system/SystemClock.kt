package app.evenstar.launcher.adapter.system

import app.evenstar.domain.common.Clock
import java.time.Instant
import java.time.ZoneId

class SystemClock : Clock {
    override fun now(): Instant = Instant.now()

    override fun zone(): ZoneId = ZoneId.systemDefault()
}
