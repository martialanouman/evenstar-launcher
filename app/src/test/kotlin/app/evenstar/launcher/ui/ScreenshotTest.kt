package app.evenstar.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.drawer.BuildDrawerSections
import app.evenstar.launcher.ui.drawer.DrawerScreen
import app.evenstar.launcher.ui.home.HomeScreen
import app.evenstar.launcher.ui.home.HomeUiState
import app.evenstar.launcher.ui.safety.SafeModeScreen
import app.evenstar.launcher.ui.theme.EvenstarTheme
import com.github.takahirom.roborazzi.captureRoboImage
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Qualifiers complets (densité comprise) : avec "w390dp-h844dp" seul, la capture sort vide.
private const val DEVICE = "-normal-long-notround-any-420dpi-keyshidden-nonav"

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// ponytail: API 36, car sous Robolectric 4.18 + API 37 seule la 1re capture de la JVM est dessinée.
// Repasser à 37 quand une version de Robolectric corrige ce rendu.
@Config(sdk = [36])
class ScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    @Config(qualifiers = "w360dp-h640dp$DEVICE")
    fun small() = capture("home_360x640")

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun phone() = capture("home_390x844")

    @Test
    @Config(qualifiers = "w600dp-h1000dp$DEVICE")
    fun tablet() = capture("home_600x1000")

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun largeText() = capture("home_390x844_text200", fontScale = 2f)

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun lightWallpaper() =
        capture("home_390x844_light_wallpaper", wallpaper = LIGHT_WALLPAPER_STAND_IN)

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun drawer() = capture("drawer_390x844") {
        val withRecents = sampleDrawer.copy(
            recents = sampleDrawer.sections.flatMap {
                it.apps
            }.take(2)
        )
        DrawerScreen(withRecents, onAppClick = {}, onClose = {})
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun safeMode() = capture("safe_mode_390x844") {
        SafeModeScreen(sampleDrawer, onAppClick = {}, onHomeSettings = {}, onRetry = {})
    }

    private val sampleDrawer = BuildDrawerSections()(
        listOf(
            "Agenda",
            "Appareil photo",
            "Banque",
            "Calculatrice",
            "Chrome",
            "Éditeur",
            "1Password"
        )
            .map { InstalledApp(AppKey("pkg.$it", "Main", UserProfileKind.PERSONAL), it) },
        emptyList()
    )

    private fun capture(
        name: String,
        fontScale: Float = 1f,
        wallpaper: Color = WALLPAPER_STAND_IN,
        screen: @Composable () -> Unit = {
            HomeScreen(HomeUiState(LocalTime.of(9, 15)), onOpenDrawer = {})
        }
    ) {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                Box(Modifier.fillMaxSize().background(wallpaper)) {
                    EvenstarTheme(dark = wallpaper.luminance() < 0.5f) {
                        screen()
                    }
                }
            }
        }
        compose.onRoot().captureRoboImage("src/test/snapshots/$name.png")
    }

    private companion object {
        // Fond neutre à la place du fond d'écran du téléphone.
        val WALLPAPER_STAND_IN = Color(0xFF0E0F12)
        val LIGHT_WALLPAPER_STAND_IN = Color(0xFFE8EEF8)
    }
}
