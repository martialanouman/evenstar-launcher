package app.evenstar.domain.notifications

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.home.HomeLayout
import app.evenstar.domain.home.SizedFavorite
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPreviewsTest {
    private val whatsapp = AppKey("pkg.whatsapp", "Main", UserProfileKind.PERSONAL)
    private val gmail = AppKey("pkg.gmail", "Main", UserProfileKind.PERSONAL)

    private fun item(
        key: String,
        pkg: String = "pkg.whatsapp",
        at: Long = 0,
        category: String? = null,
        conversation: Boolean = false,
        high: Boolean = false,
        profile: UserProfileKind = UserProfileKind.PERSONAL
    ) = NotificationItem(
        key,
        pkg,
        profile,
        "Awa Koné",
        "Message $key",
        Instant.ofEpochSecond(at),
        category,
        conversation,
        high,
        canReply = false
    )

    private val layout = HomeLayout(
        listOf(
            SizedFavorite(InstalledApp(whatsapp, "WhatsApp"), 1, 20f),
            SizedFavorite(InstalledApp(gmail, "Gmail"), 1, 20f)
        ),
        0,
        emptyList(),
        null
    )

    @Test
    fun `msg category is urgent`() =
        assertTrue(UrgencyClassifier.isUrgent(item("a", category = "msg")))

    @Test
    fun `call category is urgent`() =
        assertTrue(UrgencyClassifier.isUrgent(item("a", category = "call")))

    @Test
    fun `conversation is urgent`() =
        assertTrue(UrgencyClassifier.isUrgent(item("a", conversation = true)))

    @Test
    fun `high importance is urgent`() =
        assertTrue(UrgencyClassifier.isUrgent(item("a", high = true)))

    @Test
    fun `promo low importance is not`() =
        assertFalse(UrgencyClassifier.isUrgent(item("a", category = "promo")))

    @Test
    fun `preview attaches latest urgent item to its favorite`() {
        val previews = AttachPreviews()(
            layout,
            listOf(
                item("old", at = 1, category = "msg"),
                item("new", at = 2, category = "msg"),
                item("promo", at = 3)
            )
        )

        assertEquals("new", previews.getValue(whatsapp).latest.key)
        assertEquals(setOf(whatsapp), previews.keys)
    }

    @Test
    fun `non favorite urgent items are not attached`() {
        val previews = AttachPreviews()(
            layout,
            listOf(
                item("a", pkg = "pkg.signal", category = "msg"),
                item("b", category = "msg", profile = UserProfileKind.WORK)
            )
        )

        assertTrue(previews.isEmpty())
    }

    @Test
    fun `count of notifications per app for TalkBack`() {
        val previews = AttachPreviews()(
            layout,
            listOf(item("a", category = "msg"), item("b", category = "msg"), item("c"))
        )

        assertEquals(2, previews.getValue(whatsapp).count)
        assertEquals(listOf("a", "b"), previews.getValue(whatsapp).keys)
    }
}
