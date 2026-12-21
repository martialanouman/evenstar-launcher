package app.evenstar.launcher.ui.safety

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.drawer.BuildDrawerSections
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SafeModeScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val agenda =
        InstalledApp(AppKey("pkg.agenda", "Main", UserProfileKind.PERSONAL), "Agenda")
    private val events = mutableListOf<String>()

    private fun show() = compose.setContent {
        EvenstarTheme(dark = true) {
            SafeModeScreen(
                BuildDrawerSections()(listOf(agenda), emptyList()),
                onAppClick = { events += "app:${it.packageName}" },
                onHomeSettings = { events += "settings" },
                onRetry = { events += "retry" }
            )
        }
    }

    private fun text(id: Int) = compose.activity.getString(id)

    @Test
    fun `shows drawer and home settings button`() {
        show()

        compose.onNodeWithText("Agenda").performClick()
        compose.onNodeWithText(text(R.string.choose_other_home)).performClick()

        assertEquals(listOf("app:pkg.agenda", "settings"), events)
    }

    @Test
    fun `retry button asks to leave safe mode`() {
        show()

        compose.onNodeWithText(text(R.string.retry_evenstar)).assertIsDisplayed().performClick()

        assertEquals(listOf("retry"), events)
    }
}
