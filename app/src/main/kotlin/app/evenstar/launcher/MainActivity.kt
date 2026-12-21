package app.evenstar.launcher

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.evenstar.launcher.ui.drawer.DrawerScreen
import app.evenstar.launcher.ui.drawer.DrawerViewModel
import app.evenstar.launcher.ui.home.HomeScreen
import app.evenstar.launcher.ui.home.HomeViewModel
import app.evenstar.launcher.ui.home.Overlay
import app.evenstar.launcher.ui.home.wallpaperSupportsDarkText
import app.evenstar.launcher.ui.safety.SafeModeScreen
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.EvenstarTheme

class MainActivity : ComponentActivity() {
    private val container get() = (application as EvenstarApplication).container

    private val homeViewModel: HomeViewModel by viewModels {
        viewModelFactory {
            initializer { HomeViewModel(container.clock, container.purgeOldLaunchEvents) }
        }
    }

    private val drawerViewModel: DrawerViewModel by viewModels {
        viewModelFactory {
            initializer {
                DrawerViewModel(
                    container.appCatalog,
                    container.launchEvents,
                    container.launchApp,
                    container.buildDrawerSections
                )
            }
        }
    }

    private var safeMode by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        safeMode = container.crashLoopDetector.shouldEnterSafeMode()
        enableEdgeToEdge()
        setContent {
            // Texte clair sur fond sombre et inversement, d'après le fond d'écran (pas le thème système).
            EvenstarTheme(dark = !wallpaperSupportsDarkText()) {
                // Le retour arrière ne quitte jamais l'accueil.
                BackHandler {}
                if (safeMode) {
                    val drawer by drawerViewModel.state.collectAsStateWithLifecycle()
                    SafeModeScreen(
                        drawer.content,
                        drawerViewModel::onAppClick,
                        onHomeSettings = { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) },
                        onRetry = {
                            container.crashLoopDetector.reset()
                            safeMode = false
                        }
                    )
                    return@EvenstarTheme
                }
                val home by homeViewModel.state.collectAsStateWithLifecycle()
                val overlay by homeViewModel.overlay.collectAsStateWithLifecycle()
                Box {
                    // L'accueil s'efface sous le tiroir : l'heure ne transparaît pas à travers le voile.
                    AnimatedVisibility(
                        visible = overlay == Overlay.None,
                        enter = fadeIn(tween(EvenstarDimens.DRAWER_ANIMATION_MILLIS)),
                        exit = fadeOut(tween(EvenstarDimens.DRAWER_ANIMATION_MILLIS))
                    ) {
                        HomeScreen(
                            home,
                            onOpenDrawer = homeViewModel::onOpenDrawer,
                            onSimulateCrash = if (BuildConfig.DEBUG) ::simulateCrash else null
                        )
                    }
                    AnimatedVisibility(
                        visible = overlay == Overlay.Drawer,
                        enter =
                        slideInVertically(tween(EvenstarDimens.DRAWER_ANIMATION_MILLIS)) {
                            it / SLIDE_FRACTION
                        } +
                            fadeIn(tween(EvenstarDimens.DRAWER_ANIMATION_MILLIS)),
                        exit = fadeOut(tween(EvenstarDimens.DRAWER_ANIMATION_MILLIS))
                    ) {
                        val drawer by drawerViewModel.state.collectAsStateWithLifecycle()
                        DrawerScreen(
                            drawer.content,
                            drawerViewModel::onAppClick,
                            homeViewModel::onCloseOverlay
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        homeViewModel.onResume()
    }

    // Appui sur la touche Accueil alors que l'accueil est déjà affiché : on referme la surcouche.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homeViewModel.onCloseOverlay()
    }

    private fun simulateCrash(): Unit = error("Plantage simulé depuis le menu développeur")

    private companion object {
        // Le tiroir part d'un dixième de sa hauteur sous sa place finale.
        const val SLIDE_FRACTION = 10
    }
}
