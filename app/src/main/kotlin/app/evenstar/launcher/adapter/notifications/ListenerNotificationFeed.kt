package app.evenstar.launcher.adapter.notifications

import android.app.ActivityOptions
import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import app.evenstar.domain.notifications.NotificationActions
import app.evenstar.domain.notifications.NotificationFeed
import app.evenstar.domain.notifications.NotificationItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Une notification, ce qu'elle ouvre et son action « Répondre ». */
data class Posted(
    val item: NotificationItem,
    val contentIntent: PendingIntent?,
    val reply: Notification.Action? = null
)

/** Alimenté par [EvenstarNotificationListener] ; tout reste en mémoire. */
class ListenerNotificationFeed(private val context: Context) :
    NotificationFeed,
    NotificationActions {
    private val posted = LinkedHashMap<String, Posted>()
    private val _items = MutableStateFlow<List<NotificationItem>>(emptyList())
    private val _connected = MutableStateFlow(false)
    override val items: StateFlow<List<NotificationItem>> = _items.asStateFlow()
    override val connected: StateFlow<Boolean> = _connected.asStateFlow()

    /** Annule une notification ; null hors connexion. */
    private var cancel: ((String) -> Unit)? = null

    fun connect(cancel: (String) -> Unit, active: List<Posted>) {
        this.cancel = cancel
        posted.clear()
        active.forEach { posted[it.item.key] = it }
        _connected.value = true
        publish()
    }

    /** [update] null : la notification n'est plus à montrer (devenue « en cours », par exemple). */
    fun post(key: String, update: Posted?) {
        if (update == null) posted.remove(key) else posted[key] = update
        publish()
    }

    fun remove(key: String) {
        posted.remove(key)
        publish()
    }

    fun disconnect() {
        cancel = null
        posted.clear()
        _connected.value = false
        publish()
    }

    override fun open(key: String) {
        // Evenstar est au premier plan : il prête ce droit à l'app pour ouvrir sa conversation.
        // Sans cet accord explicite, Android bloque le démarrage (Android 14 et plus).
        @Suppress("DEPRECATION") // ALLOW_ALWAYS n'existe qu'à partir de l'API 36.
        val options = ActivityOptions.makeBasic()
            .setPendingIntentBackgroundActivityStartMode(
                ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
            )
            .toBundle()
        // L'app peut avoir annulé l'intent entre-temps : rien à ouvrir.
        runCatching { posted[key]?.contentIntent?.send(options) }
    }

    override fun reply(key: String, text: String): Boolean {
        val action = posted[key]?.reply ?: return false
        val inputs = action.remoteInputs
        val results = Bundle().apply { inputs.forEach { putCharSequence(it.resultKey, text) } }
        val filled = Intent().also { RemoteInput.addResultsToIntent(inputs, it, results) }
        // L'app peut avoir annulé l'intent entre-temps.
        return runCatching { action.actionIntent.send(context, 0, filled) }.isSuccess
    }

    override fun dismiss(key: String) {
        cancel?.invoke(key)
    }

    private fun publish() {
        _items.value = posted.values.map { it.item }.sortedBy { it.postedAt }
    }
}
