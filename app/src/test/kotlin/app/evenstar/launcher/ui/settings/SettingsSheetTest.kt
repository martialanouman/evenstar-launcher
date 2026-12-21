package app.evenstar.launcher.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.ThemeMode
import app.evenstar.domain.settings.WallpaperMode
import app.evenstar.launcher.ui.theme.EvenstarTheme
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<Any>()

    private fun show(settings: Settings = Settings()) = compose.setContent {
        EvenstarTheme(dark = true) {
            Box(Modifier.fillMaxSize()) {
                SettingsSheet(
                    settings,
                    dark = true,
                    time = LocalTime.NOON,
                    SettingsActions(
                        onDismiss = { events += "dismiss" },
                        onTheme = { events += it },
                        onAccent = { events += it },
                        onWallpaper = { events += it },
                        onTextScale = { events += it },
                        onDockEnabled = { events += "dock $it" },
                        onOpenWellbeing = { events += "wellbeing" },
                        onManageFavorites = { events += "manage" }
                    )
                )
            }
        }
    }

    @Test
    fun `each control reports its choice`() {
        show()

        compose.onNodeWithContentDescription("Clair").performClick()
        compose.onNodeWithText("Dock").performClick()
        compose.onNodeWithContentDescription("Corail").performClick()
        // La rangée des fonds défile à l'horizontale : on amène d'abord la section à l'écran.
        compose.onNodeWithText("Taille du texte").performScrollTo()
        compose.onNodeWithContentDescription("Fond Vivant").performClick()
        compose.onNodeWithContentDescription("Grand texte").performScrollTo().performClick()
        compose.onNodeWithText("Bien-être numérique").performScrollTo().performClick()
        compose.onNodeWithText("Gérer les favoris").performScrollTo().performClick()

        assertEquals(
            listOf(
                ThemeMode.LIGHT,
                "dock false",
                Accent.CORAL,
                WallpaperMode.LIVING,
                1.1f,
                "wellbeing",
                "manage"
            ),
            events
        )
    }

    @Test
    fun `current choices are selected`() {
        show(Settings(accent = Accent.SKY, dockEnabled = false))

        compose.onNodeWithContentDescription("Ciel").assertIsSelected()
        compose.onNodeWithContentDescription("Système").assertIsSelected()
        compose.onNodeWithText("Dock").assertIsOff()
    }
}
