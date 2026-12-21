package app.evenstar.launcher.ui.drawer

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.drawer.BuildDrawerSections
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.RecordingAppLauncher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DrawerViewModelTest {
    private val catalog = FakeAppCatalog()
    private val launcher = RecordingAppLauncher()
    private val vm by lazy { DrawerViewModel(catalog, launcher, BuildDrawerSections()) }

    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `state groups catalog apps`() = runTest {
        catalog.apps.value = listOf(app("Zoom"), app("Agenda"))

        val state = vm.state.first { it.content.sections.isNotEmpty() }

        assertEquals(listOf('A', 'Z'), state.content.sections.map { it.letter })
    }

    @Test
    fun `state follows catalog changes`() = runTest {
        catalog.apps.value = listOf(app("Agenda"))
        vm.state.first { it.content.sections.isNotEmpty() }

        catalog.apps.value = listOf(app("Agenda"), app("Notes"))

        assertEquals(
            listOf('A', 'N'),
            vm.state.first {
                it.content.sections.size == 2
            }.content.sections.map { it.letter }
        )
    }

    @Test
    fun `click launches with DRAWER origin`() {
        val key = app("Notes").key

        vm.onAppClick(key)

        assertEquals(listOf(key to LaunchOrigin.DRAWER), launcher.launched)
    }
}
