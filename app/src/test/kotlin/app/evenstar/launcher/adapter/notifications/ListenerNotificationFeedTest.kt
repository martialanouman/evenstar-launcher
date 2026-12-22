package app.evenstar.launcher.adapter.notifications

import android.app.Application
import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.notifications.NotificationItem
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class ListenerNotificationFeedTest {
    private val context: Application = ApplicationProvider.getApplicationContext()
    private val feed = ListenerNotificationFeed(context)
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

    @Test
    fun `reply fills remote input and sends`() {
        val action = Notification.Action.Builder(
            null,
            "Répondre",
            PendingIntent.getBroadcast(
                context,
                0,
                Intent("reply").setPackage(context.packageName),
                PendingIntent.FLAG_MUTABLE
            )
        ).addRemoteInput(RemoteInput.Builder("text").build()).build()
        feed.connect(cancelled::add, listOf(Posted(item("a", 1), null, action)))

        assertTrue(feed.reply("a", "J'arrive"))

        val sent = shadowOf(context).broadcastIntents.single()
        assertEquals("J'arrive", RemoteInput.getResultsFromIntent(sent).getCharSequence("text"))
    }

    @Test
    fun `no remote input, no reply`() {
        feed.connect(cancelled::add, listOf(Posted(item("a", 1), null)))

        assertFalse(feed.reply("a", "J'arrive"))
    }
}
