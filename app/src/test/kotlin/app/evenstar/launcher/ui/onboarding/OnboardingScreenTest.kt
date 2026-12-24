package app.evenstar.launcher.ui.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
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
import app.evenstar.launcher.ui.theme.EvenstarTheme
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OnboardingScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val notes = InstalledApp(AppKey("pkg.notes", "Main", UserProfileKind.PERSONAL), "Notes")
    private val settings = InMemorySettingsStore()
    private val favorites = InMemoryFavoriteStore()
    private val clock = FakeClock(Instant.parse("2026-12-24T10:00:00Z"))
    private val events = mutableListOf<String>()

    @Test
    fun `the whole journey, role postponed, one favorite chosen`() {
        val vm = OnboardingViewModel(
            settings,
            FakeAppCatalog(listOf(notes)),
            AddFavorite(favorites, clock, ActiveProfile(InMemoryProfileStore(), settings, clock)),
            FakeHomeRole(defaultHome = false)
        )
        compose.setContent {
            EvenstarTheme(dark = true) {
                val state by vm.state.collectAsStateWithLifecycle()
                OnboardingScreen(
                    state,
                    OnboardingActions(
                        onNext = vm::onNext,
                        onRequestRole = { events += "role" },
                        onHomeSettings = { events += "settings" },
                        onToggle = vm::onToggle,
                        onFavoritesDone = vm::onFavoritesDone,
                        onSkipFavorites = vm::onSkipFavorites,
                        onFinish = vm::onFinish
                    )
                )
            }
        }

        compose.onNodeWithContentDescription("Étape 1 sur 4").assertExists()
        compose.onNodeWithText("Commencer").performClick()
        compose.onNodeWithText("Choisir Evenstar").performClick()
        compose.onNodeWithText("Plus tard").performClick()
        compose.onNodeWithText("Notes").performClick().assertIsOn()
        compose.onNodeWithText("1 sur 10 possibles. Ils grossiront selon ton usage.").assertExists()
        compose.onNodeWithText("Continuer").performClick()
        compose.onNodeWithText("C'est prêt.").assertExists()
        compose.onNodeWithText("Voir mon écran d'accueil").performClick()
        compose.waitForIdle()

        assertEquals(listOf("role"), events)
        runBlocking {
            assertEquals(
                listOf(notes.key),
                favorites.favorites(DEFAULT_PROFILE_ID).first().map { it.key }
            )
            assertTrue(settings.settings.first().onboardingDone)
        }
    }
}
