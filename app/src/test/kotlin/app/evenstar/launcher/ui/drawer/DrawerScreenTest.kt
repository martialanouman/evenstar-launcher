package app.evenstar.launcher.ui.drawer

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.drawer.BuildDrawerSections
import app.evenstar.launcher.ui.theme.EvenstarTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DrawerScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    // Assez d'apps en « A » pour que « Éditeur » soit hors écran au départ ; des récents en tête
    // décalent la position de chaque lettre.
    private val apps = (1..40).map { app("Agenda $it") } + app("Éditeur") + app("Zoom")
    private val content = BuildDrawerSections()(apps, listOf(app("Zoom").key, app("Agenda 2").key))

    private val clicked = mutableListOf<AppKey>()
    private val toggled = mutableListOf<AppKey>()
    private var closed = false
    private val pressed = mutableListOf<AppKey>()

    private fun show() = compose.setContent {
        EvenstarTheme(dark = true) {
            DrawerScreen(
                content,
                onAppClick = { clicked += it },
                onClose = { closed = true },
                favorites = setOf(app("Agenda 1").key),
                onToggleFavorite = { toggled += it },
                onLongPress = { pressed += it.key }
            )
        }
    }

    @Test
    fun `tapping E on the rail scrolls to section E`() {
        show()

        compose.onNodeWithTag(LETTER_RAIL_TAG).performTouchInput {
            click(
                Offset(centerX, height * RAIL_LETTERS.indexOf('E').plus(0.5f) / RAIL_LETTERS.size)
            )
        }

        compose.onNodeWithText("Éditeur").assertIsDisplayed()
    }

    @Test
    fun `tapping an app reports its key`() {
        show()

        compose.onNodeWithText("Agenda 1").performClick()

        assertEquals(listOf(app("Agenda 1").key), clicked)
    }

    @Test
    fun `back closes drawer`() {
        show()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }

        assertTrue(closed)
    }

    @Test
    fun `star toggles favorite`() {
        show()

        compose.onNodeWithContentDescription("Retirer Agenda 1 des favoris").performClick()
        compose.onNodeWithContentDescription("Ajouter Agenda 10 aux favoris").performClick()

        assertEquals(listOf(app("Agenda 1").key, app("Agenda 10").key), toggled)
    }

    @Test
    fun `long press on an app reports it`() {
        show()

        compose.onNodeWithText("Zoom").performTouchInput { longClick() }

        assertEquals(listOf(app("Zoom").key), pressed)
    }
}
