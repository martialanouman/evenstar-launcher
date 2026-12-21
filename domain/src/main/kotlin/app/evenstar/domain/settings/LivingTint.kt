package app.evenstar.domain.settings

import app.evenstar.domain.common.EvenstarRules
import java.time.LocalTime

private const val FULL_TURN = 360f
private const val HALF_TURN = 180f
private const val MINUTES_PER_HOUR = 60

/**
 * Teinte du fond « Vivant » : interpolée entre les teintes repères de la journée, par le plus
 * court chemin sur le cercle, et figée par pas de `LIVING_TINT_STEP_MINUTES`.
 */
fun tintAt(time: LocalTime): Hue {
    val step = EvenstarRules.LIVING_TINT_STEP_MINUTES
    val minutes = time.hour * MINUTES_PER_HOUR + time.minute / step * step
    val keyframes = EvenstarRules.LIVING_TINT_HUES
    val span = EvenstarRules.LIVING_TINT_KEYFRAME_HOURS * MINUTES_PER_HOUR
    val index = minutes / span
    val from = keyframes[index]
    val to = keyframes[(index + 1) % keyframes.size]
    var delta = (to - from) % FULL_TURN
    if (delta > HALF_TURN) delta -= FULL_TURN
    if (delta < -HALF_TURN) delta += FULL_TURN
    val hue = from + delta * (minutes % span) / span
    return Hue((hue % FULL_TURN + FULL_TURN) % FULL_TURN)
}
