package app.evenstar.domain.fakes

import app.evenstar.domain.safety.CrashLog
import java.time.Instant

class InMemoryCrashLog : CrashLog {
    private val entries = mutableListOf<Instant>()

    override fun crashes(): List<Instant> = entries.toList()

    override fun append(t: Instant) {
        entries += t
    }

    override fun clear() = entries.clear()
}
