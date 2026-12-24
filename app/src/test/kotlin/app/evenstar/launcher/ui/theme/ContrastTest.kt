package app.evenstar.launcher.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.WallpaperMode
import app.evenstar.domain.settings.tintAt
import app.evenstar.launcher.ui.wallpaper.wallpaperColors
import java.time.LocalTime
import kotlin.math.max
import kotlin.math.min
import org.junit.Assert.assertTrue
import org.junit.Test

/** Texte des favoris lisible (WCAG AA, 4,5:1) sur chaque fond dessiné, à toute heure. */
class ContrastTest {
    private fun ratio(a: Color, b: Color): Float {
        val (l1, l2) = a.luminance() to b.luminance()
        return (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
    }

    @Test
    fun `favorite text reads on every wallpaper, both themes, all day`() {
        val slots = (0 until 24 * 60 step 15).map { LocalTime.MIN.plusMinutes(it.toLong()) }
        for (dark in listOf(true, false)) {
            val text = (if (dark) Dark else Light).onBackground
            for (mode in WallpaperMode.entries) {
                for (time in slots) {
                    wallpaperColors(mode, dark, tintAt(time))?.forEach {
                        assertTrue("$mode dark=$dark $time $it", ratio(text, it) >= 4.5f)
                    }
                }
            }
        }
    }

    /**
     * Texte d'accent (feuilles, pause, lettres du tiroir sur son voile) : 4,5:1. Sur le fond d'écran,
     * l'accent ne dessine que des icônes, les deux-points de l'horloge et la pastille : 3:1.
     */
    @Test
    fun `accent reads everywhere it is drawn, both themes, all accents`() {
        val slots = (0 until 24 * 60 step 15).map { LocalTime.MIN.plusMinutes(it.toLong()) }
        val failures = mutableListOf<String>()
        for (dark in listOf(true, false)) {
            val scheme = if (dark) Dark else Light
            val scrim = (if (dark) Color.Black else Color.White)
                .copy(alpha = EvenstarDimens.DRAWER_SCRIM_ALPHA)
            val wallpapers = WallpaperMode.entries.flatMap { mode ->
                slots.flatMap { wallpaperColors(mode, dark, tintAt(it)).orEmpty() }
            }
            val textBackgrounds = listOf(
                scheme.surfaceContainerHigh,
                scheme.background,
                scheme.onPrimary
            ) + wallpapers.map { scrim.compositeOver(it) }
            for (accent in Accent.entries) {
                val color = accentColor(accent, dark)
                val text = textBackgrounds.minOf { ratio(color, it) }
                val graphic = wallpapers.minOf { ratio(color, it) }
                if (text < 4.5f) failures += "$accent dark=$dark text=$text"
                if (graphic < 3f) failures += "$accent dark=$dark wallpaper=$graphic"
            }
        }
        assertTrue(failures.joinToString(), failures.isEmpty())
    }
}
