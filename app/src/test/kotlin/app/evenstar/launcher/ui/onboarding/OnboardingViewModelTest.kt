package app.evenstar.launcher.ui.onboarding

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.FakeHomeRole
import app.evenstar.domain.fakes.InMemoryFavoriteStore
import app.evenstar.domain.fakes.InMemoryProfileStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.favorites.AddFavorite
import app.evenstar.domain.profiles.ActiveProfile
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OnboardingViewModelTest {
    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    private val notes = app("Notes")
    private val gmail = app("Gmail")
    private val many = (1..EvenstarRules.FAVORITES_MAX + 1).map { app("App$it") }
    private val settings = InMemorySettingsStore()
    private val favorites = InMemoryFavoriteStore()
    private val role = FakeHomeRole(defaultHome = false)
    private val clock = FakeClock(Instant.parse("2026-12-24T10:00:00Z"))
    private val vm by lazy {
        OnboardingViewModel(
            settings,
            FakeAppCatalog(listOf(notes, gmail) + many),
            AddFavorite(favorites, clock, ActiveProfile(InMemoryProfileStore(), settings, clock)),
            role
        )
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `welcome leads to the home role request`() {
        vm.onNext()

        assertEquals(OnboardingStep.HOME_ROLE, vm.state.value.step)
    }

    @Test
    fun `home role step is skipped when Evenstar already is the home`() {
        role.defaultHome = true

        vm.onNext()

        assertEquals(OnboardingStep.FAVORITES, vm.state.value.step)
    }

    @Test
    fun `role granted goes to favorites`() {
        vm.onNext()
        role.defaultHome = true

        vm.onRoleResult()

        assertEquals(OnboardingStep.FAVORITES, vm.state.value.step)
    }

    @Test
    fun `role refused shows default chooser screen`() {
        vm.onNext()

        vm.onRoleResult()

        assertEquals(OnboardingStep.ROLE_REFUSED, vm.state.value.step)
    }

    @Test
    fun `role chosen in Android settings is noticed on return`() {
        vm.onNext()
        vm.onRoleResult()
        role.defaultHome = true

        vm.onResume()

        assertEquals(OnboardingStep.FAVORITES, vm.state.value.step)
    }

    @Test
    fun `favorites offer every app by name, up to the maximum`() {
        vm.onToggle(gmail.key)
        vm.onToggle(notes.key)
        many.forEach { vm.onToggle(it.key) }
        vm.onToggle(notes.key)

        val state = vm.state.value
        assertEquals("App1", state.apps.first().label)
        assertEquals(EvenstarRules.FAVORITES_MAX, state.capacity)
        assertEquals(EvenstarRules.FAVORITES_MAX - 1, state.selected.size)
        assertFalse(notes.key in state.selected)
    }

    @Test
    fun `chosen favorites are saved in the order they were picked`() = runTest {
        vm.onToggle(notes.key)
        vm.onToggle(gmail.key)

        vm.onFavoritesDone()

        assertEquals(
            listOf(notes.key, gmail.key),
            favorites.favorites(DEFAULT_PROFILE_ID).first().map { it.key }
        )
        assertEquals(OnboardingStep.READY, vm.state.value.step)
    }

    @Test
    fun `finishing sets onboardingDone`() = runTest {
        vm.onFinish()

        assertTrue(settings.settings.first().onboardingDone)
    }
}
