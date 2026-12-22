package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey

/** App soumise (ou plus) à la pause consciente. */
data class PauseRule(val key: AppKey, val active: Boolean)
