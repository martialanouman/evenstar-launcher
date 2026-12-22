package app.evenstar.launcher.adapter.notifications

import android.app.Notification
import android.service.notification.StatusBarNotification
import app.evenstar.domain.notifications.NotificationItem
import app.evenstar.launcher.adapter.system.profileKind
import java.time.Instant

object NotificationMapper {
    /**
     * null pour ce qui n'est pas un message à lire : notification en cours (musique, appel) ou
     * résumé d'un groupe, dont les messages arrivent à part.
     */
    fun map(
        sbn: StatusBarNotification,
        importanceHigh: Boolean,
        conversation: Boolean
    ): NotificationItem? {
        val notification = sbn.notification
        if (notification.flags and
            (Notification.FLAG_ONGOING_EVENT or Notification.FLAG_GROUP_SUMMARY) !=
            0
        ) {
            return null
        }
        val extras = notification.extras
        return NotificationItem(
            sbn.key,
            sbn.packageName,
            sbn.user.profileKind(),
            extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty(),
            extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty(),
            Instant.ofEpochMilli(sbn.postTime),
            notification.category,
            conversation,
            importanceHigh,
            replyAction(notification) != null
        )
    }

    /** L'action « Répondre » : celle qui attend du texte. */
    fun replyAction(notification: Notification): Notification.Action? =
        notification.actions.orEmpty().firstOrNull { !it.remoteInputs.isNullOrEmpty() }
}
