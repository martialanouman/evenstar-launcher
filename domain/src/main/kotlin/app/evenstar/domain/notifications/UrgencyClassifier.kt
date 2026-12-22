package app.evenstar.domain.notifications

/** Urgente : en aperçu sous le favori. Les autres attendent le résumé de 18:00. */
object UrgencyClassifier {
    // Valeurs de Notification.CATEGORY_MESSAGE et CATEGORY_CALL.
    private val URGENT_CATEGORIES = setOf("msg", "call")

    fun isUrgent(item: NotificationItem): Boolean =
        item.category in URGENT_CATEGORIES || item.isConversation || item.importanceHigh
}
