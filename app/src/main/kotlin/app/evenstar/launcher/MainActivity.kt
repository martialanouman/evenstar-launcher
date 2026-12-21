package app.evenstar.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.evenstar.launcher.ui.home.HomeScreen
import app.evenstar.launcher.ui.home.HomeViewModel
import app.evenstar.launcher.ui.home.wallpaperSupportsDarkText
import app.evenstar.launcher.ui.theme.EvenstarTheme

class MainActivity : ComponentActivity() {
    private val container get() = (application as EvenstarApplication).container

    private val homeViewModel: HomeViewModel by viewModels {
        viewModelFactory { initializer { HomeViewModel(container.clock) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Texte clair sur fond sombre et inversement, d'après le fond d'écran (pas le thème système).
            EvenstarTheme(dark = !wallpaperSupportsDarkText()) {
                // Le retour arrière ne quitte jamais l'accueil.
                BackHandler {}
                val state = homeViewModel.state.collectAsStateWithLifecycle()
                HomeScreen(state.value)
            }
        }
    }
}
