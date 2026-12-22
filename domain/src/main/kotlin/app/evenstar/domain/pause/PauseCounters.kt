package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class PauseCounts(val gaveUpThisWeek: Int, private val openedToday: Map<AppKey, Int>) {
    fun openedToday(key: AppKey): Int = openedToday[key] ?: 0

    val openedTodayTotal: Int get() = openedToday.values.sum()
}

/** Renoncements depuis lundi et ouvertures depuis minuit, à l'heure locale. */
class PauseCounters(private val events: PauseEventStore, private val clock: Clock) {
    operator fun invoke(): Flow<PauseCounts> {
        val today = clock.startOfToday()
        return events.eventsSince(clock.startOfWeek()).map { all ->
            PauseCounts(
                gaveUpThisWeek = all.count { it.outcome == PauseOutcome.GAVE_UP },
                openedToday = all.filter { it.outcome == PauseOutcome.OPENED && it.at >= today }
                    .groupingBy { it.key }
                    .eachCount()
            )
        }
    }
}

/** Minuit local ; le fuseau gère les jours de 23 h ou 25 h. */
internal fun Clock.startOfToday(): Instant =
    now().atZone(zone()).toLocalDate().atStartOfDay(zone()).toInstant()

private fun Clock.startOfWeek(): Instant = now().atZone(zone()).toLocalDate()
    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    .atStartOfDay(zone())
    .toInstant()
