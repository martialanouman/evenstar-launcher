package app.evenstar.domain.notifications

interface NotificationActions {
    /** Ouvre ce que la notification ouvrirait depuis la barre d'état. */
    fun open(key: String)

    fun dismiss(key: String)
}
