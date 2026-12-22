package app.evenstar.launcher.ui.search

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryLaunchEventStore
import app.evenstar.domain.fakes.InMemorySearchHistoryStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.fakes.RecordingAppLauncher
import app.evenstar.domain.fakes.RecordingExternalActions
import app.evenstar.domain.fakes.noPauseGate
import app.evenstar.domain.search.AppSearchProvider
import app.evenstar.domain.search.ContactResult
import app.evenstar.domain.search.HistoryResult
import app.evenstar.domain.search.KeywordResult
import app.evenstar.domain.search.Search
import app.evenstar.domain.search.SystemSettingResult
import app.evenstar.domain.search.WebResult
import app.evenstar.domain.search.WebSearchProvider
import app.evenstar.domain.search.contacts.Contact
import app.evenstar.domain.search.convert.ConversionSearchProvider
import app.evenstar.domain.search.history.HistorySearchProvider
import app.evenstar.domain.search.history.RecordSearch
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.search.settings.SystemSettingEntry
import app.evenstar.launcher.ui.pause.PauseRequester
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SearchViewModelTest {
    private val whatsApp =
        InstalledApp(AppKey("pkg.whatsapp", "Main", UserProfileKind.PERSONAL), "WhatsApp")
    private val launcher = RecordingAppLauncher()
    private val external = RecordingExternalActions()
    private val history = InMemorySearchHistoryStore()
    private val vm by lazy {
        SearchViewModel(
            Search(
                listOf(
                    HistorySearchProvider(history),
                    ConversionSearchProvider,
                    AppSearchProvider(FakeAppCatalog(listOf(whatsApp))),
                    WebSearchProvider
                ),
                Duration.ZERO
            ),
            LaunchApp(
                launcher,
                InMemoryLaunchEventStore(),
                noPauseGate(FakeClock(Instant.EPOCH)),
                FakeClock(Instant.EPOCH)
            ),
            external,
            RecordSearch(history, InMemorySettingsStore(), FakeClock(Instant.EPOCH)),
            PauseRequester { _, _, _ -> }
        )
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `enter launches the first result from search`() = runTest {
        backgroundScope.launch { vm.results.collect {} }
        vm.onQueryChange("wa")
        vm.results.first { it.isNotEmpty() }

        vm.onSubmit()

        assertEquals(listOf(whatsApp.key to LaunchOrigin.SEARCH), launcher.launched)
    }

    @Test
    fun `enter copies a conversion without thousands separator`() = runTest {
        backgroundScope.launch { vm.results.collect {} }
        vm.onQueryChange("50 €")
        vm.results.first { it.isNotEmpty() }

        vm.onSubmit()

        assertEquals(listOf("32797,85"), external.copied)
    }

    @Test
    fun `keyword result opens its address and records the search`() = runTest {
        val youtube = Keyword("y", "https://www.youtube.com/results?search_query={q}", "YouTube")
        vm.onQueryChange("y lofi")

        vm.onResultClick(KeywordResult(youtube, "lofi"))

        assertEquals(listOf(youtube.template to "lofi"), external.keywordsOpened)
        assertEquals(listOf("y lofi"), history.recent(5))
    }

    @Test
    fun `clearing the field shows the search just made`() = runTest {
        backgroundScope.launch { vm.results.collect {} }
        vm.onQueryChange("wa")
        vm.results.first { it.isNotEmpty() }
        vm.onSubmit()

        vm.onQueryChange("")

        assertEquals(
            listOf(HistoryResult("wa")),
            vm.results.first { r -> r.any { it.results.any { x -> x is HistoryResult } } }
                .single().results
        )
    }

    @Test
    fun `web result opens a web search`() {
        vm.onResultClick(WebResult("lofi"))

        assertEquals(listOf("lofi"), external.webSearches)
    }

    @Test
    fun `enter does nothing without results`() {
        vm.onSubmit()

        assertEquals(emptyList<Any>(), launcher.launched)
    }

    @Test
    fun `contact opens its card, its second action writes`() {
        val awa = Contact(7, "Awa Koné", "+22507000001")

        vm.onResultClick(ContactResult(awa, 0))
        vm.onMessage(awa)

        assertEquals(listOf(7L), external.contactsOpened)
        assertEquals(listOf("+22507000001"), external.texted)
    }

    @Test
    fun `system setting opens its screen`() {
        vm.onResultClick(SystemSettingResult(SystemSettingEntry("wifi", "Wi-Fi", emptyList()), 0))

        assertEquals(listOf("wifi"), external.systemSettingsOpened)
    }
}
