package app.evenstar.domain.apps

/** Android ne donne les raccourcis des apps qu'à l'écran d'accueil par défaut. */
interface HomeRole {
    fun isDefaultHome(): Boolean

    fun hasShortcutHostPermission(): Boolean
}
