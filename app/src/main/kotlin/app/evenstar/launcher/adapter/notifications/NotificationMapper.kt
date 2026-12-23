package app.evenstar.launcher.adapter.notifications

import android.app.Notification
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.notifications.ConversationMessage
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
            replyAction(notification) != null,
            messages(notification)
        )
    }

    /** Fin de la conversation (MessagingStyle) ; l'expéditeur de l'utilisateur devient null. */
    private fun messages(notification: Notification): List<ConversationMessage> {
        val style = NotificationCompat.MessagingStyle
            .extractMessagingStyleFromNotification(notification) ?: return emptyList()
        val me = style.user.name?.toString()
        return style.messages.takeLast(EvenstarRules.QUICK_REPLY_MESSAGES).map {
            val sender = it.person?.name?.toString()?.takeUnless { name -> name == me }
            ConversationMessage(sender, it.text?.toString().orEmpty())
        }
    }

    /** L'action « Répondre » : celle qui attend du texte. */
    fun replyAction(notification: Notification): Notification.Action? =
        notification.actions.orEmpty().firstOrNull { !it.remoteInputs.isNullOrEmpty() }
}
