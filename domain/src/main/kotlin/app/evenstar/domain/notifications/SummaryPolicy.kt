package app.evenstar.domain.notifications

import java.time.LocalTime

/** « Résumé de 18:00 · N non urgentes » : [items] attendent d'être lues ou effacées. */
data class SummaryBadge(val time: LocalTime, val items: List<NotificationItem>) {
    val count: Int get() = items.size
}

/** Aucune tâche planifiée : la pastille se calcule quand on regarde l'accueil. */
object SummaryPolicy {
    fun visibleSummary(
        items: List<NotificationItem>,
        now: LocalTime,
        summaryTime: LocalTime
    ): SummaryBadge? {
        if (now < summaryTime) return null
        val waiting = items.filterNot(UrgencyClassifier::isUrgent)
        return if (waiting.isEmpty()) null else SummaryBadge(summaryTime, waiting)
    }
}
