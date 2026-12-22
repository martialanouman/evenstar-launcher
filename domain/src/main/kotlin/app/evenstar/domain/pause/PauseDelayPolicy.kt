package app.evenstar.domain.pause

import app.evenstar.domain.common.EvenstarRules
import java.time.Duration

object PauseDelayPolicy {
    fun delayFor(opensToday: Int, base: Duration): Duration = minOf(
        base + EvenstarRules.PAUSE_STEP.multipliedBy(opensToday.toLong()),
        EvenstarRules.PAUSE_MAX
    )
}
