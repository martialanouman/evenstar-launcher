package app.evenstar.domain.common

/** Écrans d'autres apps ouverts depuis Evenstar. */
interface ExternalActions {
    /** Recherche web dans l'app choisie par Android. */
    fun webSearch(query: String)

    /** Bien-être numérique, ou les réglages Android s'il est absent. */
    fun openDigitalWellbeing()
}
