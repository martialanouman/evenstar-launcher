package app.evenstar.domain.profiles

import java.time.DayOfWeek
import java.time.LocalDateTime

/**
 * Profil actif : la plage commencée le plus récemment l'emporte ; hors de toute plage, le profil
 * par défaut. Un choix manuel tient jusqu'au prochain début ou fin de plage.
 */
object ActiveProfileResolver {
    fun resolve(
        profiles: List<FavoriteProfile>,
        now: LocalDateTime,
        manual: ManualProfileChoice?
    ): FavoriteProfile {
        val chosen = manual
            ?.takeIf { it.madeInSlotStartingAt == slotStart(profiles, now) }
            ?.let { choice -> profiles.find { it.id == choice.profileId } }
        return chosen
            ?: windows(profiles, now).filter { now >= it.start && now < it.end }
                .maxByOrNull { it.start }?.profile
            ?: profiles.first { it.id == DEFAULT_PROFILE_ID }
    }

    fun choose(profiles: List<FavoriteProfile>, profileId: Long, now: LocalDateTime) =
        ManualProfileChoice(profileId, slotStart(profiles, now))

    /** Dernier début ou fin de plage passé ; [LocalDateTime.MIN] si aucun profil n'a de plage. */
    private fun slotStart(profiles: List<FavoriteProfile>, now: LocalDateTime): LocalDateTime =
        windows(profiles, now).flatMap { listOf(it.start, it.end) }.filter { it <= now }.maxOrNull()
            ?: LocalDateTime.MIN

    private class Window(
        val profile: FavoriteProfile,
        val start: LocalDateTime,
        val end: LocalDateTime
    )

    // Une semaine en arrière suffit : les plages se répètent chaque semaine.
    private fun windows(profiles: List<FavoriteProfile>, now: LocalDateTime): List<Window> =
        profiles.filter { it.enabled && it.id != DEFAULT_PROFILE_ID }.flatMap { p ->
            (0L..DayOfWeek.entries.size).map { now.toLocalDate().minusDays(it) }
                .filter { it.dayOfWeek in p.days }
                .map { day ->
                    val start = day.atTime(p.start)
                    val endDay = if (p.end > p.start) day else day.plusDays(1)
                    Window(p, start, endDay.atTime(p.end))
                }
        }
}
