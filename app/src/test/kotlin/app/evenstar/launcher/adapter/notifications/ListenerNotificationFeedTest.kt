package app.evenstar.launcher.adapter.notifications

import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.notifications.NotificationItem
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListenerNotificationFeedTest {
    private val feed = ListenerNotificationFeed()
    private val cancelled = mutableListOf<String>()

    private fun item(key: String, at: Long) = NotificationItem(
        key,
        "pkg.whatsapp",
        UserProfileKind.PERSONAL,
        "Awa",
        "Salut",
        Instant.ofEpochSecond(at),
        "msg",
        isConversation = false,
        importanceHigh = false,
        canReply = false
    )

    @Test
    fun `connect publishes active notifications, newest last`() {
        feed.connect(cancelled::add, listOf(Posted(item("b", 2), null), Posted(item("a", 1), null)))

        assertTrue(feed.connected.value)
        assertEquals(listOf("a", "b"), feed.items.value.map { it.key })
    }

    @Test
    fun `posted replaces, removed drops`() {
        feed.connect(cancelled::add, listOf(Posted(item("a", 1), null)))

        feed.post("a", Posted(item("a", 3), null))
        feed.post("b", Posted(item("b", 2), null))
        feed.remove("a")

        assertEquals(listOf("b"), feed.items.value.map { it.key })
    }

    @Test
    fun `an ignored update removes the previous version`() {
        feed.connect(cancelled::add, listOf(Posted(item("a", 1), null)))

        feed.post("a", null)

        assertTrue(feed.items.value.isEmpty())
    }

    @Test
    fun `dismiss asks Android to cancel`() {
        feed.connect(cancelled::add, listOf(Posted(item("a", 1), null)))

        feed.dismiss("a")

        assertEquals(listOf("a"), cancelled)
    }

    @Test
    fun `listener disconnect sets connected false`() {
        feed.connect(cancelled::add, listOf(Posted(item("a", 1), null)))

        feed.disconnect()
        feed.dismiss("a")

        assertFalse(feed.connected.value)
        assertTrue(feed.items.value.isEmpty())
        assertTrue(cancelled.isEmpty())
    }
}
