package app.evenstar.launcher.ui.wallpaper

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import app.evenstar.domain.settings.Hue
import app.evenstar.domain.settings.WallpaperMode
import app.evenstar.domain.settings.tintAt
import java.time.LocalTime

/** Fond dessiné par Evenstar ; rien pour [WallpaperMode.SYSTEM], le fond Android reste visible. */
@Composable
fun EvenstarWallpaper(mode: WallpaperMode, dark: Boolean, time: LocalTime, modifier: Modifier) {
    val hue = tintAt(time)
    val colors = remember(mode, dark, hue) { wallpaperColors(mode, dark, hue) } ?: return
    // ponytail: « Teinté » vertical ; le prototype l'incline à 160°, écart à peine visible.
    Box(modifier.background(Brush.verticalGradient(colors)))
}

/** Couleurs de haut en bas ; null pour le fond Android. Testées par `ContrastTest`. */
fun wallpaperColors(mode: WallpaperMode, dark: Boolean, hue: Hue): List<Color>? = when (mode) {
    WallpaperMode.SYSTEM -> null
    WallpaperMode.LIVING -> if (dark) {
        listOf(
            Color.hsv(hue.degrees, LIVING_DARK_SAT, LIVING_DARK_TOP),
            Color.hsv(hue.degrees, LIVING_DARK_SAT, LIVING_DARK_MID),
            Color.hsv(
                (hue.degrees + LIVING_DARK_SHIFT) % FULL_TURN,
                LIVING_DARK_LOW_SAT,
                LIVING_DARK_LOW
            )
        )
    } else {
        listOf(
            Color.hsv(hue.degrees, LIVING_LIGHT_TOP_SAT, LIVING_LIGHT_TOP),
            Color.hsv(hue.degrees, LIVING_LIGHT_LOW_SAT, LIVING_LIGHT_LOW)
        )
    }
    WallpaperMode.PLAIN -> if (dark) {
        listOf(
            DARK_PLAIN,
            DARK_PLAIN
        )
    } else {
        listOf(LIGHT_PLAIN, LIGHT_PLAIN)
    }
    WallpaperMode.GRADIENT -> if (dark) {
        listOf(DARK_PLAIN, Color(0xFF1C2233))
    } else {
        listOf(LIGHT_PLAIN, Color(0xFFDDE4F1))
    }
    WallpaperMode.TINTED -> if (dark) {
        listOf(Color(0xFF0B0A12), Color(0xFF241538))
    } else {
        listOf(LIGHT_PLAIN, Color(0xFFEEDFCB))
    }
}

// Couleurs du prototype. « Vivant » reprend ses saturations et luminosités, la teinte suit l'heure.
private val DARK_PLAIN = Color(0xFF0E0F12)
private val LIGHT_PLAIN = Color(0xFFF6F5F1)
private const val LIVING_DARK_SAT = 0.58f
private const val LIVING_DARK_TOP = 0.10f
private const val LIVING_DARK_MID = 0.25f
private const val LIVING_DARK_SHIFT = 40f
private const val LIVING_DARK_LOW_SAT = 0.43f
private const val LIVING_DARK_LOW = 0.29f
private const val LIVING_LIGHT_TOP_SAT = 0.08f
private const val LIVING_LIGHT_TOP = 0.98f
private const val LIVING_LIGHT_LOW_SAT = 0.18f
private const val LIVING_LIGHT_LOW = 0.95f
private const val FULL_TURN = 360f
