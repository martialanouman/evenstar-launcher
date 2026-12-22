package app.evenstar.domain.pause

import app.evenstar.domain.common.EvenstarRules
import java.time.LocalTime

/** Quand la pause s'applique : toujours, ou le soir (20:00–07:00, à cheval sur minuit). */
enum class PauseSchedule {
    ALWAYS,
    EVENING;

    fun covers(time: LocalTime): Boolean = when (this) {
        ALWAYS -> true
        EVENING ->
            time >= EvenstarRules.PAUSE_EVENING_START ||
                time < EvenstarRules.PAUSE_EVENING_END
    }
}
