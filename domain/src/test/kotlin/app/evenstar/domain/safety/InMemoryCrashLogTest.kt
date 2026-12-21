package app.evenstar.domain.safety

import app.evenstar.domain.contracts.CrashLogContract
import app.evenstar.domain.fakes.InMemoryCrashLog

class InMemoryCrashLogTest : CrashLogContract() {
    override fun newLog(): CrashLog = InMemoryCrashLog()
}
