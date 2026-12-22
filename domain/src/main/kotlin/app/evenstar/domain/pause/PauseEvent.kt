package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey
import java.time.Instant

enum class PauseOutcome { GAVE_UP, OPENED }

/** Issue d'une pause ; [intention] et [durationMinutes] seulement si l'app a été ouverte. */
data class PauseEvent(
    val key: AppKey,
    val at: Instant,
    val outcome: PauseOutcome,
    val intention: String?,
    val durationMinutes: Int?
)
