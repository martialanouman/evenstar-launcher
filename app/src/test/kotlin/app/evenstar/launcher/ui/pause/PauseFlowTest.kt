package app.evenstar.launcher.ui.pause

import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryLaunchEventStore
import app.evenstar.domain.fakes.InMemoryPauseEventStore
import app.evenstar.domain.fakes.InMemoryPauseRuleStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.fakes.RecordingAppLauncher
import app.evenstar.domain.fakes.RecordingPauseReminder
import app.evenstar.domain.pause.CompletePause
import app.evenstar.domain.pause.PauseCounters
import app.evenstar.domain.pause.PauseGate
import app.evenstar.domain.pause.PauseOutcome
import app.evenstar.domain.pause.PauseRule
import app.evenstar.launcher.ui.theme.EvenstarTheme
import java.time.Instant
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
class PauseFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = FakeClock(Instant.parse("2026-12-21T10:00:00Z"))
    private val youtube =
        InstalledApp(AppKey("pkg.youtube", "Main", UserProfileKind.PERSONAL), "YouTube")
    private val events = InMemoryPauseEventStore()
    private val launcher = RecordingAppLauncher()
    private val launchApp = LaunchApp(
        launcher,
        InMemoryLaunchEventStore(),
        PauseGate(
            InMemoryPauseRuleStore(listOf(PauseRule(youtube.key, active = true))),
            events,
            InMemorySettingsStore(),
            clock
        ),
        clock
    )
    private val vm = PauseViewModel(
        FakeAppCatalog(listOf(youtube)),
        PauseCounters(events, clock),
        CompletePause(events, RecordingPauseReminder(), clock),
        launchApp
    )

    private fun show() {
        compose.setContent {
            val state by vm.state.collectAsStateWithLifecycle()
            EvenstarTheme(dark = true) {
                state?.let {
                    PauseOverlay(
                        it,
                        PauseActions(
                            vm::onContinue,
                            vm::onIntention,
                            vm::onDuration,
                            vm::onOpen,
                            vm::onGiveUp
                        )
                    )
                }
            }
        }
        // L'appui sur le favori : la barrière demande la pause au lieu de lancer.
        runBlocking { launchApp.orPause(youtube.key, LaunchOrigin.FAVORITE, vm::onPauseRequired) }
        compose.waitForIdle()
    }

    private fun waitSeconds(seconds: Long) {
        ShadowLooper.idleMainLooper(seconds, TimeUnit.SECONDS)
        compose.waitForIdle()
    }

    @Test
    fun `favorite under pause breathes, asks why and how long, then opens`() {
        show()

        compose.onNodeWithText("Tu ouvres YouTube.").assertExists()
        compose.onNodeWithText("Continuer dans 5").assertIsNotEnabled()
        waitSeconds(5)
        compose.onNodeWithText("Continuer").assertIsEnabled().performClick()

        compose.onNodeWithText("Pourquoi ouvrir YouTube ?").assertExists()
        compose.onNodeWithText("Choisis une intention").assertIsNotEnabled()
        compose.onNodeWithText("Me détendre").performScrollTo().performClick()
        compose.onNodeWithText("20 min").performScrollTo().performClick()
        compose.onNodeWithText("Ouvrir pour 20 min").performClick()
        compose.waitForIdle()

        assertEquals(listOf(youtube.key to LaunchOrigin.FAVORITE), launcher.launched)
        assertEquals(PauseOutcome.OPENED, events.events.value.single().outcome)
        compose.onNodeWithText("Pourquoi ouvrir YouTube ?").assertDoesNotExist()
    }

    @Test
    fun `giving up closes the pause without opening`() {
        show()

        compose.onNodeWithText("Plutôt non").performClick()
        compose.waitForIdle()

        assertEquals(emptyList<Any>(), launcher.launched)
        assertEquals(PauseOutcome.GAVE_UP, events.events.value.single().outcome)
        compose.onNodeWithText("Tu ouvres YouTube.").assertDoesNotExist()
    }

    @Test
    fun `circle stays still when Android animations are off`() {
        Settings.Global.putFloat(
            ApplicationProvider.getApplicationContext<android.content.Context>().contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            0f
        )
        show()

        // Une animation infinie empêcherait l'écran de devenir inactif.
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithText("Tu ouvres YouTube.").assertExists()
    }
}
