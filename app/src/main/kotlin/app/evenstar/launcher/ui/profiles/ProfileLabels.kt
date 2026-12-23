package app.evenstar.launcher.ui.profiles

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.profiles.FavoriteProfile
import app.evenstar.launcher.R
import java.time.DayOfWeek

/** « Lun – ven · 08:00 – 18:00 », « Sam – dim · toute la journée ». */
@Composable
internal fun scheduleLabel(profile: FavoriteProfile): String {
    if (profile.id == DEFAULT_PROFILE_ID) return stringResource(R.string.profile_fallback)
    val hours = if (profile.start == profile.end) {
        stringResource(R.string.all_day)
    } else {
        stringResource(R.string.day_range, profile.start.toString(), profile.end.toString())
    }
    return stringResource(R.string.schedule, daysLabel(profile.days), hours)
}

/** Tous les jours, une suite « Lun – ven », sinon la liste « Lun, mer ». */
@Composable
private fun daysLabel(days: Set<DayOfWeek>): String {
    val names = stringArrayResource(R.array.day_short)
    val sorted = days.sorted()
    val consecutive = sorted.zipWithNext().all { (a, b) -> b.value == a.value + 1 }
    return when {
        days.isEmpty() -> stringResource(R.string.no_day)
        days.size == DayOfWeek.entries.size -> stringResource(R.string.every_day)
        sorted.size > 1 && consecutive -> stringResource(
            R.string.day_range,
            names[sorted.first().ordinal],
            names[sorted.last().ordinal].lowercase()
        )
        else -> sorted.joinToString(", ") { names[it.ordinal] }
    }
}
