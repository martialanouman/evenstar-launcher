package app.evenstar.domain.profiles

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

/** Un jeu de favoris et sa plage. [end] avant [start] : la plage passe minuit ; égaux : toute la journée. */
data class FavoriteProfile(
    val id: Long,
    val name: String,
    val days: Set<DayOfWeek>,
    val start: LocalTime,
    val end: LocalTime,
    val enabled: Boolean
)

/** Profil choisi à la main, et le début de la plage où le choix a été fait. */
data class ManualProfileChoice(val profileId: Long, val madeInSlotStartingAt: LocalDateTime)
