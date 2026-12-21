package app.evenstar.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

private val Dark = darkColorScheme(
    onBackground = Color(0xFFF2F2F0),
    onSurfaceVariant = Color(0xFFA0A3AB),
    primary = Color(0xFFF0B94F),
    // Accent lisible sur une surface inversée (bandeau « Annuler »).
    inversePrimary = Color(0xFF8A5A00),
    // Feuille d'appui long et ses séparateurs.
    surfaceContainerHigh = Color(0xFF1A1B21),
    surfaceVariant = Color(0x14FFFFFF)
)

private val Light = lightColorScheme(
    onBackground = Color(0xFF16171A),
    onSurfaceVariant = Color(0xFF575A63),
    primary = Color(0xFF8A5A00),
    inversePrimary = Color(0xFFF0B94F),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceVariant = Color(0x0F000000)
)

@Composable
fun EvenstarTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}

/**
 * Couleur opposée au texte, pour les voiles et les ombres : Android ne donne qu'une teinte moyenne
 * du fond d'écran, le voile garde le texte lisible sur une zone qui contredit cette moyenne.
 */
@Composable
fun contrastColor(): Color = if (MaterialTheme.colorScheme.onBackground.luminance() >
    HALF_LUMINANCE
) {
    Color.Black
} else {
    Color.White
}

private const val HALF_LUMINANCE = 0.5f
