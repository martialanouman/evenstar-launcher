package app.evenstar.domain.apps

import app.evenstar.domain.common.AppKey

/** Raccourci publié par une app (« Nouveau message », « Domicile »…). */
data class AppShortcut(val id: String, val label: String, val key: AppKey)
