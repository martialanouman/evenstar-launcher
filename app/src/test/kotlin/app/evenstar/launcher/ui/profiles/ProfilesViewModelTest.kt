package app.evenstar.launcher.ui.profiles

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryFavoriteStore
import app.evenstar.domain.fakes.InMemoryProfileStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.profiles.ActiveProfile
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.profiles.SaveProfile
import java.time.Instant
import java.time.LocalTime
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

class ProfilesViewModelTest {
    // Lundi 21 décembre 2026, 17:00 à Paris.
    private val clock = FakeClock(Instant.parse("2026-12-21T16:00:00Z"))
    private val evening = InMemoryProfileStore.DEFAULT.copy(
        id = 2,
        name = "Soir",
        start = LocalTime.of(19, 0),
        end = LocalTime.of(23, 0)
    )
    private val profiles = InMemoryProfileStore(evening)
    private val favorites = InMemoryFavoriteStore()
    private val settings = InMemorySettingsStore()
    private val active = ActiveProfile(profiles, settings, clock)
    private val notes = app("Notes")
    private val maps = app("Cartes")
    private val vm by lazy {
        ProfilesViewModel(
            profiles,
            favorites,
            FakeAppCatalog(listOf(notes, maps)),
            active,
            SaveProfile(profiles, favorites, clock)
        )
    }

    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `rows list each profile with its installed favorites`() = runTest {
        favorites.add(notes.key, DEFAULT_PROFILE_ID, clock.now())
        favorites.add(maps.key, evening.id, clock.now())
        favorites.add(AppKey("pkg.gone", "Main", UserProfileKind.PERSONAL), evening.id, clock.now())

        val state = vm.state.first { it.rows.size == 2 }

        assertEquals(listOf(listOf(notes), listOf(maps)), state.rows.map { it.favorites })
        assertEquals(listOf(maps, notes), state.candidates)
        assertEquals(DEFAULT_PROFILE_ID, state.activeId)
    }

    @Test
    fun `choosing a profile makes it active`() = runTest {
        vm.onChoose(evening.id)

        assertEquals(evening.id, vm.state.first { it.activeId == evening.id }.activeId)
    }

    @Test
    fun `automatic switching can be turned off`() = runTest {
        vm.onAutomatic(false)

        assertEquals(false, vm.state.first { !it.automatic }.automatic)
    }

    @Test
    fun `saving keeps the selected favorites`() = runTest {
        vm.onSave(evening.copy(id = 0, name = "Week-end"), setOf(notes.key))

        val row = vm.state.first { it.rows.size == 3 }.rows.last()
        assertEquals("Week-end" to listOf(notes), row.profile.name to row.favorites)
    }

    @Test
    fun `delete removes a profile but never the default one`() = runTest {
        vm.onDelete(evening.id)
        vm.onDelete(DEFAULT_PROFILE_ID)

        assertEquals(listOf(DEFAULT_PROFILE_ID), profiles.all.value.map { it.id })
    }
}
