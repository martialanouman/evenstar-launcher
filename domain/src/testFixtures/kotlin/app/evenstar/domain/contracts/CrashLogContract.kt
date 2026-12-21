package app.evenstar.domain.contracts

import app.evenstar.domain.safety.CrashLog
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

/** Contrat de [CrashLog], exécuté contre le fake et contre chaque adaptateur. */
abstract class CrashLogContract {
    protected abstract fun newLog(): CrashLog

    private val first = Instant.parse("2026-12-21T10:00:00Z")
    private val second = Instant.parse("2026-12-21T10:00:30Z")

    @Test
    fun `appended crashes are returned in order`() {
        val log = newLog()

        log.append(first)
        log.append(second)

        assertEquals(listOf(first, second), log.crashes())
    }

    @Test
    fun `clear empties log`() {
        val log = newLog()
        log.append(first)

        log.clear()

        assertEquals(emptyList<Instant>(), log.crashes())
    }
}
