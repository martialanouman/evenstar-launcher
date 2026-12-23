package app.evenstar.domain.notifications

import app.evenstar.domain.common.UserProfileKind
import java.time.Instant

/**
 * Une notification, en mémoire seulement. Android ne dit pas quelle activité l'a émise : elle se
 * rattache à une app par son paquet et son profil.
 */
data class NotificationItem(
    val key: String,
    val packageName: String,
    val profile: UserProfileKind,
    val title: String,
    val text: String,
    val postedAt: Instant,
    val category: String?,
    val isConversation: Boolean,
    val importanceHigh: Boolean,
    val canReply: Boolean,
    /** Derniers messages de la conversation, du plus ancien au plus récent ; vide hors messagerie. */
    val messages: List<ConversationMessage> = emptyList()
)

/** [sender] null : message de l'utilisateur. */
data class ConversationMessage(val sender: String?, val text: String)
