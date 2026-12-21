package app.evenstar.domain.usage

import app.evenstar.domain.common.AppKey

/** Nombre d'ouvertures par app sur la fenêtre demandée. */
@JvmInline
value class UsageScores(val byApp: Map<AppKey, Int>) {
    operator fun get(key: AppKey): Int = byApp[key] ?: 0
}
