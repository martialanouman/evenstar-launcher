package app.evenstar.domain.notifications

import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.common.UserProfileKind
import java.time.Instant
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SummaryPolicyTest {
    private fun item(key: String, category: String? = null) = NotificationItem(
        key,
        "pkg.youtube",
        UserProfileKind.PERSONAL,
        "Nouvelle vidéo",
        "",
        Instant.EPOCH,
        category,
        isConversation = false,
        importanceHigh = false,
        canReply = false
    )

    private val items = listOf(item("a"), item("b", category = "msg"), item("c"))
    private val six = EvenstarRules.SUMMARY_DEFAULT_TIME

    @Test
    fun `no badge before 18 00`() =
        assertNull(SummaryPolicy.visibleSummary(items, LocalTime.of(17, 59), six))

    @Test
    fun `badge after 18 00 counts non urgent items`() {
        val badge = SummaryPolicy.visibleSummary(items, LocalTime.of(18, 0), six)!!

        assertEquals(six, badge.time)
        assertEquals(listOf("a", "c"), badge.items.map { it.key })
        assertEquals(2, badge.count)
    }

    @Test
    fun `no badge when zero non urgent`() =
        assertNull(SummaryPolicy.visibleSummary(listOf(item("b", "msg")), LocalTime.of(20, 0), six))

    @Test
    fun `custom summary time respected`() {
        val nine = LocalTime.of(21, 0)

        assertNull(SummaryPolicy.visibleSummary(items, LocalTime.of(20, 0), nine))
        assertEquals(2, SummaryPolicy.visibleSummary(items, nine, nine)?.count)
    }
}
