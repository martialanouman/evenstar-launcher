package app.evenstar.domain.common

/** Écrans d'autres apps ouverts depuis Evenstar. */
interface ExternalActions {
    /** Recherche web dans l'app choisie par Android. */
    fun webSearch(query: String)

    /** Bien-être numérique, ou les réglages Android s'il est absent. */
    fun openDigitalWellbeing()

    /** Ouvre [template] avec `{q}` remplacé par [query] encodée pour une URL. */
    fun openKeyword(template: String, query: String)

    /** Copie un texte ; Android confirme lui-même la copie. */
    fun copyToClipboard(text: String)

    /** Composeur avec [number] prérempli : l'appel reste à confirmer, sans autorisation. */
    fun dial(number: String)

    /** Nouveau SMS vers [number]. */
    fun sms(number: String)

    /** Écran des réglages Android ouvert par l'action [id], ou l'accueil des réglages. */
    fun openSystemSetting(id: String)

    /** Page d'Evenstar dans les réglages Android, pour y rendre une autorisation refusée. */
    fun openAppDetails()
}
