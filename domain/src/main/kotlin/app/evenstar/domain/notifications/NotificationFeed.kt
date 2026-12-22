package app.evenstar.domain.notifications

import kotlinx.coroutines.flow.StateFlow

/** Notifications en cours, tant qu'Android donne l'accès à Evenstar. */
interface NotificationFeed {
    val items: StateFlow<List<NotificationItem>>

    /** false : accès retiré ou service coupé par Android. */
    val connected: StateFlow<Boolean>
}
