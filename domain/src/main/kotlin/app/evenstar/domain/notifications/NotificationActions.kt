package app.evenstar.domain.notifications

interface NotificationActions {
    /** Ouvre ce que la notification ouvrirait depuis la barre d'état. */
    fun open(key: String)

    fun dismiss(key: String)

    /** Réponse rapide, sans ouvrir l'app. false : l'app n'en propose pas, ou l'envoi a échoué. */
    fun reply(key: String, text: String): Boolean
}
