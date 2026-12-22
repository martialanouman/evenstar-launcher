package app.evenstar.domain.notifications

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.home.HomeLayout

/** Notifications urgentes d'un favori : la plus récente en aperçu, toutes pour « Effacer ». */
data class NotificationPreview(val latest: NotificationItem, val keys: List<String>) {
    val count: Int get() = keys.size
}

class AttachPreviews {
    operator fun invoke(
        layout: HomeLayout,
        items: List<NotificationItem>
    ): Map<AppKey, NotificationPreview> {
        val urgent = items.filter(UrgencyClassifier::isUrgent)
            .groupBy { it.packageName to it.profile }
        return layout.favorites.mapNotNull { favorite ->
            val key = favorite.app.key
            val own = urgent[key.packageName to key.profile] ?: return@mapNotNull null
            key to NotificationPreview(own.maxBy { it.postedAt }, own.map { it.key })
        }.toMap()
    }
}
