package app.evenstar.launcher.ui.home

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.home.DockApp
import app.evenstar.domain.home.DockRole
import app.evenstar.domain.home.SizedFavorite
import app.evenstar.launcher.ui.theme.EvenstarTheme
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var opened = 0
    private val clicked = mutableListOf<AppKey>()
    private val removed = mutableListOf<AppKey>()
    private var managed = 0
    private val docked = mutableListOf<AppKey>()
    private val frequent = mutableListOf<AppKey>()
    private val promoted = mutableListOf<AppKey>()
    private val pressed = mutableListOf<String>()

    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    private val actions = HomeActions(
        onOpenDrawer = { opened++ },
        onFavoriteClick = { clicked += it },
        onManageFavorites = { managed++ },
        onDoneEditing = {},
        onRemoveFavorite = { removed += it },
        onFavoritesArea = { _, _ -> },
        onDockClick = { docked += it },
        onFrequentClick = { frequent += it },
        onAddFavorite = { promoted += it },
        onLongPress = { pressed += it.label }
    )

    private fun show(state: HomeUiState = HomeUiState(LocalTime.NOON), editing: Boolean = false) =
        compose.setContent {
            EvenstarTheme(dark = true) { HomeScreen(state, editing, actions) }
        }

    private fun withFavorites(count: Int, hidden: Int = 0) = HomeUiState(
        LocalTime.NOON,
        (1..count).map { SizedFavorite(app("App $it"), 0, 20f) },
        hidden
    )

    @Test
    fun `swipe up opens drawer`() {
        show()

        compose.onRoot().performTouchInput { swipeUp() }

        assertEquals(1, opened)
    }

    @Test
    fun `all apps button opens drawer`() {
        show()

        compose.onNodeWithText("Toutes les apps").performClick()

        assertEquals(1, opened)
    }

    @Test
    fun `tapping favorite reports its key`() {
        show(withFavorites(2))

        compose.onNodeWithText("App 2").performClick()

        assertEquals(listOf(app("App 2").key), clicked)
    }

    @Test
    fun `more button opens favorites management`() {
        show()

        compose.onNodeWithContentDescription("Gérer les favoris").performClick()

        assertEquals(1, managed)
    }

    @Test
    fun `management shows visible over total favorites`() {
        show(withFavorites(5, hidden = 2), editing = true)

        compose.onNodeWithText("5 / 7", substring = true).assertExists()
    }

    @Test
    fun `management removes a favorite`() {
        show(withFavorites(2), editing = true)

        compose.onNodeWithContentDescription("Retirer App 1 des favoris").performClick()

        assertEquals(listOf(app("App 1").key), removed)
    }

    @Test
    fun `no favorites shows how to add one`() {
        show()

        compose.onNodeWithText("Touche l'étoile", substring = true).assertExists()
    }

    @Test
    fun `dock and frequent apps report their key`() {
        val phone = app("Téléphone")
        val notes = app("Notes")
        show(
            HomeUiState(
                LocalTime.NOON,
                frequent = listOf(notes),
                dock = listOf(DockApp(DockRole.PHONE, phone))
            )
        )

        compose.onNodeWithContentDescription("Téléphone").performClick()
        compose.onNodeWithText("Notes").performClick()
        compose.onNodeWithContentDescription("Ajouter Notes aux favoris").performClick()

        assertEquals(listOf(phone.key), docked)
        assertEquals(listOf(notes.key), frequent)
        assertEquals(listOf(notes.key), promoted)
    }

    @Test
    fun `long press on favorite, frequent and dock reports the app`() {
        show(
            withFavorites(1).copy(
                frequent = listOf(app("Notes")),
                dock = listOf(DockApp(DockRole.PHONE, app("Téléphone")))
            )
        )

        compose.onNodeWithText("App 1").performTouchInput { longClick() }
        compose.onNodeWithText("Notes").performTouchInput { longClick() }
        compose.onNodeWithContentDescription("Téléphone").performTouchInput { longClick() }

        assertEquals(listOf("App 1", "Notes", "Téléphone"), pressed)
    }
}
