package app.evenstar.domain.safety

import java.time.Instant

/** Journal des plantages, écrit de façon synchrone depuis le handler de plantage. */
interface CrashLog {
    fun crashes(): List<Instant>

    fun append(t: Instant)

    fun clear()
}
