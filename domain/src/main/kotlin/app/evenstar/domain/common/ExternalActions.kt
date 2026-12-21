package app.evenstar.domain.common

/** Écrans d'autres apps ouverts depuis Evenstar. */
fun interface ExternalActions {
    /** Bien-être numérique, ou les réglages Android s'il est absent. */
    fun openDigitalWellbeing()
}
