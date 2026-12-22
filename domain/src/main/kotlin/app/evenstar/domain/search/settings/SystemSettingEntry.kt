package app.evenstar.domain.search.settings

/** Écran des réglages Android : [id] est l'action qui l'ouvre, [keywords] d'autres mots pour le trouver. */
data class SystemSettingEntry(val id: String, val label: String, val keywords: List<String>)
