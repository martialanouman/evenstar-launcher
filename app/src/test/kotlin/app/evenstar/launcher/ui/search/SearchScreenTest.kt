package app.evenstar.launcher.ui.search

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.drawer.BuildDrawerSections
import app.evenstar.domain.search.AppResult
import app.evenstar.domain.search.HistoryResult
import app.evenstar.domain.search.SearchResult
import app.evenstar.domain.search.SearchSection
import app.evenstar.domain.search.SectionResults
import app.evenstar.domain.search.WebResult
import app.evenstar.launcher.ui.drawer.DrawerScreen
import app.evenstar.launcher.ui.drawer.DrawerSearch
import app.evenstar.launcher.ui.theme.EvenstarTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SearchScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val whatsApp =
        InstalledApp(AppKey("pkg.whatsapp", "Main", UserProfileKind.PERSONAL), "WhatsApp")
    private val queries = mutableListOf<String>()
    private val clicked = mutableListOf<SearchResult>()
    private val pressed = mutableListOf<InstalledApp>()
    private var submitted = 0

    private fun show(history: List<String> = emptyList()) = compose.setContent {
        var results by remember { mutableStateOf(emptyList<SectionResults>()) }
        EvenstarTheme(dark = true) {
            DrawerScreen(
                BuildDrawerSections()(listOf(whatsApp), emptyList()),
                onAppClick = {},
                onClose = {},
                onLongPress = { pressed += it },
                search = DrawerSearch(
                    results,
                    onQueryChange = { query ->
                        queries += query
                        results = if (query.isBlank()) {
                            listOf(
                                SectionResults(
                                    SearchSection.HISTORY,
                                    history.map(::HistoryResult)
                                )
                            ).filter { it.results.isNotEmpty() }
                        } else {
                            listOf(
                                SectionResults(SearchSection.APPS, listOf(AppResult(whatsApp, 0))),
                                SectionResults(SearchSection.WEB, listOf(WebResult(query)))
                            )
                        }
                    },
                    onResultClick = { clicked += it },
                    onSubmit = { submitted++ }
                )
            )
        }
    }

    private val field get() = compose.onNode(hasSetTextAction())

    @Test
    fun `field is focused on opening with a blank query`() {
        show()

        field.assertIsFocused()
        assertEquals(listOf(""), queries)
    }

    @Test
    fun `enter runs the first result`() {
        show()
        field.performTextInput("wa")

        field.performImeAction()

        assertEquals(1, submitted)
    }

    @Test
    fun `tapping a result runs it`() {
        show()
        field.performTextInput("wa")

        compose.onNodeWithText("Chercher « wa » sur le web").performClick()

        assertEquals(listOf<SearchResult>(WebResult("wa")), clicked)
    }

    @Test
    fun `app result shows its name without initial`() {
        show()
        field.performTextInput("wa")

        compose.onNodeWithText("WhatsApp").assertExists()
        compose.onNodeWithText("W").assertDoesNotExist()
    }

    @Test
    fun `actions button opens the app menu`() {
        show()
        field.performTextInput("wa")

        compose.onNodeWithContentDescription("Actions pour WhatsApp").performClick()

        assertEquals(listOf(whatsApp), pressed)
    }

    @Test
    fun `clear button empties the query and brings back the list`() {
        show()
        field.performTextInput("wa")

        compose.onNodeWithContentDescription("Effacer la recherche").performClick()

        assertEquals("", queries.last())
        compose.onNodeWithText("Chercher « wa » sur le web").assertDoesNotExist()
        compose.onNodeWithText("WhatsApp").assertExists()
    }

    @Test
    fun `past search shows on top and fills the field, cursor at the end`() {
        show(history = listOf("lofi"))

        compose.onNodeWithText("lofi").assertIsDisplayed().performClick()
        field.performTextInput(" hip hop")

        field.assertTextEquals("lofi hip hop")
        assertEquals("lofi hip hop", queries.last())
    }
}
