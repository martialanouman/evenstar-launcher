package app.evenstar.domain.apps

import app.evenstar.domain.common.AppKey

/** Ouvre la page « Infos de l'app » d'Android. */
fun interface AppInfoOpener {
    fun open(key: AppKey)
}
