package app.evenstar.launcher.adapter.notifications

import android.app.Notification
import android.app.PendingIntent
import android.app.Person
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Process
import android.os.UserHandle
import android.service.notification.StatusBarNotification
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.notifications.ConversationMessage
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NotificationMapperTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun builder() = Notification.Builder(context, "chat")
        .setSmallIcon(android.R.drawable.sym_def_app_icon)
        .setContentTitle("Awa Koné")
        .setContentText("On se retrouve à 19h ?")
        .setCategory(Notification.CATEGORY_MESSAGE)

    private fun sbn(notification: Notification, user: UserHandle = Process.myUserHandle()) =
        StatusBarNotification(
            "pkg.whatsapp",
            "pkg.whatsapp",
            7,
            null,
            0,
            0,
            0,
            notification,
            user,
            POSTED_AT
        )

    @Test
    fun `maps text, category, time and profile`() {
        val item = NotificationMapper.map(
            sbn(builder().build()),
            importanceHigh = true,
            conversation = false
        )!!

        assertEquals("pkg.whatsapp", item.packageName)
        assertEquals(UserProfileKind.PERSONAL, item.profile)
        assertEquals("Awa Koné", item.title)
        assertEquals("On se retrouve à 19h ?", item.text)
        assertEquals("msg", item.category)
        assertEquals(Instant.ofEpochMilli(POSTED_AT), item.postedAt)
        assertTrue(item.importanceHigh)
        assertFalse(item.canReply)
    }

    @Test
    fun `work profile notification keeps its profile`() {
        val item = NotificationMapper.map(
            sbn(builder().build(), UserHandle.getUserHandleForUid(WORK_UID)),
            false,
            false
        )!!

        assertEquals(UserProfileKind.WORK, item.profile)
    }

    @Test
    fun `reply action is detected`() {
        val reply = Notification.Action.Builder(
            null,
            "Répondre",
            PendingIntent.getBroadcast(context, 0, Intent("reply"), PendingIntent.FLAG_MUTABLE)
        ).addRemoteInput(RemoteInput.Builder("text").build()).build()

        val item = NotificationMapper.map(sbn(builder().addAction(reply).build()), false, true)!!

        assertTrue(item.canReply)
        assertTrue(item.isConversation)
    }

    @Test
    fun `keeps the last messages of the conversation, own replies unnamed`() {
        val me = Person.Builder().setName("Moi").build()
        val awa = Person.Builder().setName("Awa Koné").build()
        val style = Notification.MessagingStyle(me)
        (1..5).forEach { style.addMessage("Message $it", it.toLong(), awa) }
        style.addMessage("J'arrive", 6, me)

        val item = NotificationMapper.map(sbn(builder().setStyle(style).build()), false, true)!!

        assertEquals(
            (2..5).map { ConversationMessage("Awa Koné", "Message $it") } +
                ConversationMessage(null, "J'arrive"),
            item.messages
        )
    }

    @Test
    fun `no messaging style, no conversation`() = assertTrue(
        NotificationMapper.map(sbn(builder().build()), false, false)!!.messages.isEmpty()
    )

    @Test
    fun `ongoing notifications are ignored`() =
        assertNull(NotificationMapper.map(sbn(builder().setOngoing(true).build()), false, false))

    @Test
    fun `group summaries are ignored`() = assertNull(
        NotificationMapper.map(
            sbn(builder().setGroup("g").setGroupSummary(true).build()),
            false,
            false
        )
    )

    private companion object {
        const val POSTED_AT = 1_766_400_000_000L

        // Utilisateur 10, le profil travail habituel.
        const val WORK_UID = 1_000_000
    }
}
