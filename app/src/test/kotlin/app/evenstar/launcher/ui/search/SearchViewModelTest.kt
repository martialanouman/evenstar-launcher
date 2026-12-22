package app.evenstar.launcher.ui.search

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryLaunchEventStore
import app.evenstar.domain.fakes.RecordingAppLauncher
import app.evenstar.domain.fakes.RecordingExternalActions
import app.evenstar.domain.search.AppSearchProvider
import app.evenstar.domain.search.Search
import app.evenstar.domain.search.WebResult
import app.evenstar.domain.search.WebSearchProvider
import app.evenstar.domain.search.convert.ConversionSearchProvider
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
    private val vm by lazy {
        SearchViewModel(
            Search(
                listOf(
                    ConversionSearchProvider,
                    AppSearchProvider(FakeAppCatalog(listOf(whatsApp))),
                    WebSearchProvider
                ),
                Duration.ZERO
            ),
            LaunchApp(launcher, InMemoryLaunchEventStore(), FakeClock(Instant.EPOCH)),
            external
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
    fun `web result opens a web search`() {
        vm.onResultClick(WebResult("lofi"))

        assertEquals(listOf("lofi"), external.webSearches)
    }

    @Test
    fun `enter does nothing without results`() {
        vm.onSubmit()

        assertEquals(emptyList<Any>(), launcher.launched)
    }
}
