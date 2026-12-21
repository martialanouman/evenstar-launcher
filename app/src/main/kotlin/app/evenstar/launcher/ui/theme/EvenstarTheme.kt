package app.evenstar.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import app.evenstar.domain.settings.Accent

internal val Dark = darkColorScheme(
    onBackground = Color(0xFFF2F2F0),
    onSurfaceVariant = Color(0xFFA0A3AB),
    // Feuille d'appui long et ses séparateurs.
    surfaceContainerHigh = Color(0xFF1A1B21),
    surfaceVariant = Color(0x14FFFFFF)
)

internal val Light = lightColorScheme(
    onBackground = Color(0xFF16171A),
    onSurfaceVariant = Color(0xFF575A63),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceVariant = Color(0x0F000000)
)

// Accents du prototype : la variante claire se lit sur fond clair, la sombre sur fond sombre.
private val DarkAccents = mapOf(
    Accent.AMBER to Color(0xFFF0B94F),
    Accent.MINT to Color(0xFF6FD6B0),
    Accent.CORAL to Color(0xFFFF8F7A),
    Accent.SKY to Color(0xFF8CB8FF)
)
private val LightAccents = mapOf(
    Accent.AMBER to Color(0xFF8A5A00),
    Accent.MINT to Color(0xFF0B7A5A),
    Accent.CORAL to Color(0xFFB3361F),
    Accent.SKY to Color(0xFF1F5FBF)
)

fun accentColor(accent: Accent, dark: Boolean): Color =
    (if (dark) DarkAccents else LightAccents).getValue(accent)

/** [textScale] s'ajoute à la taille du texte d'Android, pour tout l'écran. */
@Composable
fun EvenstarTheme(
    dark: Boolean = isSystemInDarkTheme(),
    accent: Accent = Accent.AMBER,
    textScale: Float = 1f,
    content: @Composable () -> Unit
) {
    val colors = (if (dark) Dark else Light).copy(
        primary = accentColor(accent, dark),
        // Bandeau « Annuler » : surface inversée, donc l'accent de l'autre thème.
        inversePrimary = accentColor(accent, !dark)
    )
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale * textScale)
    ) {
        MaterialTheme(colorScheme = colors, content = content)
    }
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
