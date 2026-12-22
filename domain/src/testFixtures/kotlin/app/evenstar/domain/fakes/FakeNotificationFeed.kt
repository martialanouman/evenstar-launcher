package app.evenstar.domain.fakes

import app.evenstar.domain.notifications.NotificationActions
import app.evenstar.domain.notifications.NotificationFeed
import app.evenstar.domain.notifications.NotificationItem
import kotlinx.coroutines.flow.MutableStateFlow

class FakeNotificationFeed(items: List<NotificationItem> = emptyList(), connected: Boolean = true) :
    NotificationFeed,
    NotificationActions {
    override val items = MutableStateFlow(items)
    override val connected = MutableStateFlow(connected)
    val opened = mutableListOf<String>()

    override fun open(key: String) {
        opened += key
    }

    override fun dismiss(key: String) {
        items.value = items.value.filterNot { it.key == key }
    }
}
