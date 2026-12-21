package app.evenstar.launcher.ui.longpress

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import app.evenstar.domain.apps.AppShortcut
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LongPressMenu
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.launcher.ui.theme.EvenstarTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LongPressSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private val maps = InstalledApp(AppKey("pkg.maps", "Main", UserProfileKind.PERSONAL), "Maps")
    private val home = AppShortcut("home", "Domicile", maps.key)
    private val events = mutableListOf<String>()

    private fun show(menu: LongPressMenu) = compose.setContent {
        EvenstarTheme(dark = true) {
            Box(Modifier.fillMaxSize()) {
                LongPressSheet(
                    LongPressUiState(maps, menu),
                    LongPressActions(
                        onDismiss = { events += "dismiss" },
                        onShortcut = { events += it.id },
                        onToggleFavorite = { events += "favorite" },
                        onAppInfo = { events += "info" },
                        onUninstall = { events += "uninstall" }
                    )
                )
            }
        }
    }

    @Test
    fun `rows report their action`() {
        show(LongPressMenu(listOf(home), isFavorite = false, canUninstall = true))

        compose.onNodeWithText("Domicile").performClick()
        compose.onNodeWithText("Ajouter aux favoris").performClick()
        compose.onNodeWithText("Infos de l'app").performClick()
        compose.onNodeWithText("Désinstaller").performClick()
        compose.onNodeWithContentDescription("Fermer le menu").performTouchInput {
            click(topCenter)
        }

        assertEquals(listOf("home", "favorite", "info", "uninstall", "dismiss"), events)
    }

    @Test
    fun `favorite app offers removal, system app has no uninstall`() {
        show(LongPressMenu(emptyList(), isFavorite = true, canUninstall = false))

        compose.onNodeWithText("Retirer des favoris").assertExists()
        compose.onNodeWithText("Désinstaller").assertDoesNotExist()
    }
}
