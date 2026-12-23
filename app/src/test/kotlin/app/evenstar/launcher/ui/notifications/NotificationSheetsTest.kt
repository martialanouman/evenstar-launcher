package app.evenstar.launcher.ui.notifications

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.notifications.ConversationMessage
import app.evenstar.domain.notifications.NotificationItem
import app.evenstar.launcher.ui.home.SummaryEntry
import app.evenstar.launcher.ui.theme.EvenstarTheme
import java.time.Instant
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NotificationSheetsTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<String>()

    private fun message(canReply: Boolean) = NotificationItem(
        "n1",
        "pkg.whatsapp",
        UserProfileKind.PERSONAL,
        "Awa Koné",
        "On se retrouve à 19h ?",
        Instant.EPOCH,
        "msg",
        isConversation = true,
        importanceHigh = false,
        canReply = canReply
    )

    private fun showReply(
        canReply: Boolean,
        failed: Boolean = false,
        messages: List<ConversationMessage> = emptyList()
    ) = compose.setContent {
        EvenstarTheme(dark = true) {
            Box {
                QuickReplySheet(
                    "WhatsApp",
                    message(canReply).copy(messages = messages),
                    failed,
                    onReply = { events += "reply $it" },
                    onOpen = { events += "open" },
                    onDismiss = { events += "close" }
                )
            }
        }
    }

    @Test
    fun `reply field sends the typed text`() {
        showReply(canReply = true)

        compose.onNodeWithText("On se retrouve à 19h ?").assertExists()
        compose.onNodeWithText("Envoyer").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Répondre à Awa Koné").performTextInput(" J'arrive ")
        compose.onNodeWithText("Envoyer").performClick()

        assertEquals(listOf("reply J'arrive"), events)
    }

    @Test
    fun `conversation shows its last messages, own replies as Moi`() {
        showReply(
            canReply = true,
            messages = listOf(
                ConversationMessage("Awa Koné", "Tu viens ce soir ?"),
                ConversationMessage(null, "Oui, vers 19h"),
                ConversationMessage("Awa Koné", "On se retrouve à 19h ?")
            )
        )

        compose.onNodeWithText("Tu viens ce soir ?").assertExists()
        compose.onNodeWithText("Moi").assertExists()
        compose.onNodeWithText("Oui, vers 19h").assertExists()
        compose.onNodeWithText("On se retrouve à 19h ?").assertExists()
    }

    @Test
    fun `no remote input shows only Open`() {
        showReply(canReply = false)

        compose.onNodeWithContentDescription("Répondre à Awa Koné").assertDoesNotExist()
        compose.onNodeWithText("Ouvrir WhatsApp").performClick()

        assertEquals(listOf("open"), events)
    }

    @Test
    fun `failed reply says to open the app`() {
        showReply(canReply = true, failed = true)

        compose.onNodeWithText("Envoi impossible. Ouvre l'app pour répondre.").assertExists()
    }

    @Test
    fun `summary lists apps with their count and clears all`() {
        compose.setContent {
            EvenstarTheme(dark = true) {
                Box {
                    SummarySheet(
                        LocalTime.of(18, 0),
                        listOf(SummaryEntry("YouTube", 3), SummaryEntry("Drive", 1)),
                        onClearAll = { events += "clear" },
                        onDismiss = {}
                    )
                }
            }
        }

        compose.onNodeWithText("Résumé de 18:00").assertExists()
        compose.onNodeWithText("3 notifications").assertExists()
        compose.onNodeWithText("1 notification").assertExists()
        compose.onNodeWithText("Tout effacer").performClick()

        assertEquals(listOf("clear"), events)
    }
}
